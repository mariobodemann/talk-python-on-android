from cryptography.hazmat.primitives import serialization
from yubihsm import YubiHsm
from yubihsm.defs import CAPABILITY, ALGORITHM, OBJECT
from yubihsm.objects import SymmetricKey


class PyHsm:
    def __init__(self, log = lambda x: print(x)):
        self.hsm = None
        self.session = None
        self.log = log

    def connect(self, host: str):
        self.hsm = YubiHsm.connect(host)
        self.session = self.hsm.create_session_derived(1, 'password')
        self.log(f'session created: {self.session}')

    def disconnect(self):
        self.session.close()
        self.hsm.close()

    def generate_key(self, key_id: int):
        self.log('Generating key')
        self.key = SymmetricKey.generate(
            self.session,
            key_id,
            'SymmetricKey',
            1,
            CAPABILITY.ENCRYPT_ECB | CAPABILITY.DECRYPT_ECB,
            ALGORITHM.AES256
        )
        self.log(self.key)

    def locate_key(self, key_id: int):
        self.key = self.session.get_object(
            key_id,
            OBJECT.SYMMETRIC_KEY
        )

    def delete_key(self):
        self.key.delete()

    def encrypt(self, message: bytes) -> bytes:
        return self.key.encrypt_ecb(make_16(message))
    
    def decrypt(self, blob: bytes) -> bytes:
        return strip_zeros(self.key.decrypt_ecb(make_16(blob)))

    def sign(self, to_sign: str) -> str | None:
        self.log(f'input:  {to_sign}')
        signature = self.key.sign_ecdsa(to_sign.encode())
        signed = signature.hex()
        self.log(f'signed: {signed}')

        return signed

def make_16(blob:bytes) -> bytes:
    if len(blob) % 16 != 0:
        return bytes(blob + b'\x00' * (16 - len(blob) % 16))
    else:
        return bytes(blob)

def strip_zeros(blob:bytes) -> bytes:
    while blob[-1] == 0:
        blob = blob[:-1]

    return blob

if __name__ == '__main__':
    hsm = PyHsm()

    hsm.connect('http://localhost:12345')
    hsm.locate_key(1337)
    #hsm.delete_key()
    #hsm.generate_key(1337)

    message = input('Message to encrypt: ')
    blob = hsm.encrypt(message.encode())
    print(f'blob: {blob.hex()}')

    output = hsm.decrypt(blob)
    print(f'output: "{output.decode()}" / {output}')
    
    hsm.disconnect()
