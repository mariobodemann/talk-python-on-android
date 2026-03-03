from PyHsm import PyHsm
from flask import Flask
from flask import request

class ProxyHsm:
    def __init__(self, hsm_connector_host:str, proxy_port:int, log = lambda x: print(x)):
        log('connecting to hsm')
        self.log = log
        self.hsm = PyHsm(log)
        self.hsm.connect(hsm_connector_host)

        log('connected')
        self.hsm.locate_key(1337)
        self.port = proxy_port
    
    def start(self):
        self.log('starting proxy')
        app = Flask('Hsm.Proxy')

        @app.post('/encrypt')
        def encrypt():
            message = request.get_data()
            return f'"{self.hsm.encrypt(message).hex()}"'
        
        @app.post('/decrypt')
        def decrypt():
            message = bytes.fromhex(request.get_data(as_text=True).strip('"'))
            print(message)
            return self.hsm.decrypt(message)

        @app.post('/sign')
        def sign():
            message = request.get_data()
            return self.hsm.sign(message)
        
        app.run(port=self.port)


if __name__ == '__main__':
    import requests
    port = 0xC0DE
    host = f'http://localhost:{port}/'
    proxy = ProxyHsm(hsm_connector_host='http://10.0.2.2:12345', proxy_port=port)
    proxy.start()

    print('\n\nThanks for using termux, flask and yubihsm')

