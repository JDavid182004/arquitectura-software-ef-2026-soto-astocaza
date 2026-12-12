"""Verifica una publicacion real y permite comparar persistencia entre reinicios.

Ejemplos, con Python 3.10 o superior:
  python verificar_publicacion.py https://DOMINIO --id 61 --capturar antes.json
  # Reiniciar el servicio Spring Boot desde el hosting.
  python verificar_publicacion.py https://DOMINIO --id 61 --comparar antes.json

No crea ni modifica datos. Ejecutar primero la coleccion Postman publica y usar
el ID de la solicitud creada alli. No se aceptan URL locales como hosting.
"""
import argparse
import datetime
import json
import urllib.request
from pathlib import Path
from urllib.parse import urlsplit


def comprobar_url(value):
    parsed = urlsplit(value)
    if parsed.scheme != 'https' or not parsed.hostname:
        raise ValueError('Debe indicar una URL publica HTTPS')
    if parsed.hostname in {'localhost', '127.0.0.1', '::1'}:
        raise ValueError('Localhost no acredita hosting publico')
    if parsed.username or parsed.password or parsed.query or parsed.fragment:
        raise ValueError('La URL base no debe contener credenciales, consulta ni fragmento')
    return value.rstrip('/')


def obtener(base, ruta, json_result=True):
    with urllib.request.urlopen(base + ruta, timeout=60) as response:
        contenido = response.read().decode('utf-8')
        if response.status != 200:
            raise RuntimeError(f'HTTP inesperado: {response.status}')
        return json.loads(contenido) if json_result else contenido


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('base_url')
    parser.add_argument('--id', type=int, required=True)
    modos = parser.add_mutually_exclusive_group(required=True)
    modos.add_argument('--capturar', type=Path)
    modos.add_argument('--comparar', type=Path)
    args = parser.parse_args()
    base = comprobar_url(args.base_url)
    solicitud = obtener(base, f'/api/solicitudes/{args.id}')
    historial = obtener(base, f'/api/solicitudes/{args.id}/historial')
    dashboard = obtener(base, '/api/dashboard')
    web = obtener(base, f'/solicitudes/{args.id}', json_result=False)
    assert solicitud['id'] == args.id, 'La API devolvio otro ID'
    assert solicitud['codigo'] in web, 'El registro API no aparece en la web'
    assert historial, 'La solicitud no tiene historial'
    assert isinstance(dashboard['totalSolicitudes'], int), 'Dashboard invalido'
    datos = {'solicitud': solicitud, 'historial': historial}
    resultado = {'baseUrl': base, 'fecha': datetime.datetime.now(datetime.timezone.utc).isoformat(), 'datos': datos, 'api_visible_en_web': True}
    if args.capturar:
        args.capturar.write_text(json.dumps(resultado, ensure_ascii=False, indent=2), encoding='utf-8')
        print('Captura previa guardada. Reinicie SOLO Spring Boot y ejecute --comparar.')
    else:
        antes = json.loads(args.comparar.read_text(encoding='utf-8-sig'))
        assert antes['baseUrl'] == base, 'La captura pertenece a otro hosting'
        assert antes['datos'] == datos, 'El ID, estado, version o historial cambiaron'
        resultado['persistencia_tras_reinicio'] = True
        salida = args.comparar.with_name('persistencia-produccion.json')
        salida.write_text(json.dumps(resultado, ensure_ascii=False, indent=2), encoding='utf-8')
        print(f'Persistencia y API/web correctas. Evidencia: {salida}')


if __name__ == '__main__':
    main()
