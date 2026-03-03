---
title: "Python on Android"
sub_title: How to use Python libraries in Android apps
author: Mario Bodemann
options:
  h1_slide_titles: true
---

# (Disclaimer: _Mario Bodemann_)

* Android Developer Advocate @ Yubico
  * We do YubiKeys
  * Come talk to me for a chance to get one
* Ask me about 
  * FIDO 2 / WebAuthn / Passkeys
  * Android app development
  * Building and sewing **things**
* I use Python alongside Kotlin (#noHate)

<!-- end_slide -->

# The Task: Decrypt and Encrypt text on Android

<!-- pause -->
<!-- column_layout: [2, 2] -->
<!-- column: 0 -->

![image:width:85%](yubihsm.png)

<!-- pause -->

<!-- column: 1 -->

*Idea: Use YubiHSM*

* *H*ardware
* *S*ecurity
* *M*odule
* Can encrypy/decrypt
  * And much more
  * Private key stays
* Library exist

<!-- end_slide -->

![image:width:100%](python-logo.png)

<!-- end_slide -->

# Python: Hello World

## 🙋🙋‍♀️🙋‍♂️

###  Who has written something in Python before?

<!-- pause -->

###  Who has written something for Android before?

<!-- end_slide -->

# Python: Hello World

<!-- column_layout: [2, 3] -->
<!-- column: 0 -->

My reasons
* Low WTFs per minute
* Runs everywhere (Linux, Mac, Windows, Android)
  * We ignore iOS 🫢
* Compilation at runtime
* Fast
  * in developing
  * in execution

<!-- column: 1 -->

~~~ python +exec
def hello(name):
  print(f"Hello World, {name}!")

hello('Talent Arena')
~~~

<!-- end_slide -->

# YubiHSM: How I Use It (💻)

~~~ python +exec
/// # do not mind the man behond the curtain
/// import sys
/// sys.path += ['android/app/src/main/python']
/// from PyHsm import PyHsm
hsm = PyHsm()
hsm.connect('http://localhost:12345')
hsm.locate_key(1337)
print(hsm.key)
/// hsm.disconnect()
~~~
<!-- end_slide -->

# YubiHSM: How I Use It (💻)
~~~ python +exec
/// import sys
/// sys.path += ['android/app/src/main/python']
/// from PyHsm import PyHsm
/// hsm = PyHsm()
/// hsm.connect('http://localhost:12345')
/// hsm.locate_key(1337)
message = 'Hello Talent Arena'
blob = hsm.encrypt(message.encode())
print(f'blob: {blob.hex()}')                        
/// hsm.disconnect()
~~~
<!-- end_slide -->

# YubiHSM: How I Use It (💻)
~~~ python +exec
/// import sys
/// sys.path += ['android/app/src/main/python']
/// from PyHsm import PyHsm
/// hsm = PyHsm()
/// hsm.connect('http://localhost:12345')
/// hsm.locate_key(1337)
/// message = 'Hello Talent Arena'
/// blob = hsm.encrypt(message.encode())
result = hsm.decrypt(blob)
print(result)
/// hsm.disconnect()
~~~

<!-- end_slide -->

<!-- jump_to_middle -->
# Python on Android

## Now what? Termux!

<!-- end_slide -->

# Python on Android: Termux

https://termux.org

(*Install through 'F-Droid'*)

* Runs a terminal as an Android app
* Contains Usual \*nix tools
* Can install open source tools
* Python is OSS 

<!-- end_slide -->

# DEMO: Termux in Android (Emulator)

~~~ bash +exec
echo 'start emulator'
/// ~/Library/Android/sdk/emulator/emulator -no-snapshot @Pixel_9a
~~~

<!-- end_slide -->

# DEMO: Termux in Android (App)

~~~ bash +exec
adb shell am start com.termux/com.termux.HomeActivity
~~~

<!-- end_slide -->

# DEMO: Termux in Android (cli)

~~~ bash
ls
~~~

~~~ bash
cowsay 'hello Talent Arena'
~~~

~~~ bash
termux-dialog -t 'Question' -i 'Talent Arena?'
~~~

### But also

~~~ bash
python
~~~

<!-- end_slide -->

# Local Webserver

## From Python running in Termux to Android app

* Python local Server on Android
  * Local Web Server
  * Server receives requests from app
  * Server talks to YubiHsm through library

* Android App
  * Jetpack Compose UI
  * Retrofit for networking layer

<!-- end_slide -->

# Python Webserver - Flask 🧪

~~~ python
from flask import Flask, request
~~~
<!-- pause -->
~~~ python
app = Flask('HSM.Proxy')
~~~
<!-- pause -->
~~~ python
@app.post('/encrypt')
def encrypt():
  message = request.get_data()
  return hsm.encrypt(message)
~~~
<!-- pause -->
~~~ python
app.run()
~~~

<!-- end_slide -->

# DEMO: *Flask server on Android*

* Open Termux
* Run Python flask WebServer

~~~ bash +exec 
adb shell input text python\\ ProxyHsm.py\\\&
~~~
<!-- end_slide -->

# DEMO: *Flask server on Android*

* Test server with `curl`

~~~ bash +exec 
adb shell input text 'curl\ localhost:49374/encrypt\ -d\ "foo"'
~~~

<!-- end_slide -->

![image:width:100%](pyweb-curl.png)

<!-- end_slide -->

<!-- jump_to_middle -->
# The other half: Android HTTP Client App

<!-- end_slide -->

# Android app

* "default" Android App
* MVVM
* Retrofit
* KotlinX Serialization
* Coroutines

* No tests, because YOLO
{: .hidden }

<!-- end_slide -->

![image:width:100%](pyweb-android-ui.png)

<!-- end_slide -->

# Retrofit Service

~~~ kotlin
interface PythonWebService {
    @POST("/encrypt")
    suspend fun encrypt(
        @Body message: String
    ): String

    // similar for '/decrypt'
}
~~~

<!-- end_slide -->

# Backend

~~~ kotlin
class PythonBackend {
  private val service = Retrofit
    // add converters etc.
    .create(PythonService::class.java)

  suspend fun encrypt(message: String) =
    service
      .encrypt(message)

  // same for decrypt
}
~~~

<!-- end_slide -->

# Compose UI: Entry Point

~~~ kotlin
AppView(
    encrypt = ::encrypt,
    decrypt = ::decrypt,
)
~~~

<!-- end_slide -->

# Compose UI: Calling

~~~ kotlin
Button(
    onClick = {
        encryptedText = encrypt(plainText)
    }
) { Text("⬇️") }
~~~

<!-- end_slide -->

# Service Interaction

~~~ kotlin
    private fun encrypt(message: String): String = try {
        val result = hsm.encrypt(message)
        result
    } catch (e: Exception) {
        Log.e("MAinPY", "Couldn't encrypt.", e)
        ""
    }
~~~

<!-- end_slide -->

<!-- jump_to_middle -->

# DEMO: Android calling Python Web

~~~ bash +exec
adb shell am start de.bodemann.fraktur/de.bodemann.python.MainActiviy
~~~

<!-- end_slide -->

# Step Back: Summary Sofar

good                        | not so good
----------------------------|---------
clean separation (work/ui)  | android:usesCleartextTraffic="true" 👀
flexible                    | manual python dependencies
native                      | webserver needs restarts
fast                        | **developer and __user__ experience 🧐**  

<!-- end_slide -->

<!-- jump_to_middle -->
# Chaquopy

## Python Runtime Embedded in Android App

<!-- end_slide -->

# Chaquopy

> https://chaquo.com/

* embedding Python runtime in Android App 🤯
* Android -> Python **&&** Python -> Android 🤯
* *Wonderous 🤯*

<!-- end_slide -->

# Chakotay Plugin Dependencies

libs.versions.toml

~~~ toml
[versions]
python="16.1.0"

[plugins]
python={id="com.chaquo.python",version.ref="python"}
~~~

<!-- end_slide -->

# Chaquopy Dependency Usage

_in /build.gradle.kts_
~~~ gradle
alias(libs.plugins.python) apply false
~~~ 

_in /app/build.gradle.kts_
~~~ gradle
alias(libs.plugins.python)
~~~

<!-- end_slide -->

# Configuration

_in /app/build.gradle.kts_
~~~ gradle
chaquopy {
    defaultConfig {
        pip {
            install("requests")
            install("cryptography")
            install("yubihsm")
        }

        version = "3.13"
    }
}
~~~

<!-- end_slide -->

# Back To Kotlin: Setup in Service

~~~ kotlin
val python: Python by lazy {
  if (!Python.isStarted()) {
    Python.start(
      AndroidPlatform(context)
    )
  }

  Python.getInstance()
}
~~~

🤯

<!-- end_slide -->

# 'Bind' Python in Kotlin

_in /app/src/main/java/..._
_and /app/src/main/python/🤯_
~~~ kotlin
suspend fun encrypt(
  message: String
): String {
  val hsm = python.getModule("ProxyHsm")
  
  val result = hsm.callAttr(
    "encrypt", 
    message 
  )
}
~~~

<!-- end_slide -->

<!-- jump_to_middle -->

# DEMO of embeded Python

* Replacing the service with python instead of web

# 🤯

<!-- end_slide -->

# What Now and Why?

* Think of python only libraries
* Think of language quirks in python / kotlin
* Think of your own skills

<!-- end_slide -->

# What not and how?

* NumPy: Works
* MatPlotLib: Works
  * **DEMO(?)**
* SciPy: No

* **YOUR**Py
  * Depends on native packages
  * Request new ones
    * https://github.com/chaquo/chaquopy/issues

<!-- end_slide -->

# Summary

* [Termux](https://termux.org)
  * Unix like Terminal on the go
  * Experiment with OSS software
* [WebServer](https://flask.palletsprojects.com/)
  * Make your phone into a server
  * Serving versus surfing 🏄
* [Embedding](https://chaquo.com/)
  * Make your app speak Python
  * Use all^1 of your Python libraries
  * Nice separation of work and design

<!-- end_slide -->

# Thanks

## Questions

### Answers

github.com/mariobodemann/talk-python-on-android

linkedin.com/in/mariobodemann
