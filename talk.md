---
title: "Python on Android"
sub_title: How to use Python libraries in Android apps.
author: Mario Bodemann
---

# (Disclaimer: _Mario Bodemann_)

* Android Developer Advocate @ Yubico
  * We do YubiKeys
  * Come talk to me for a chance to get one
* Ask me about 
  * FIDO 2 / WebAuthn 
  * Android Development
  * Building and sewing things
* I use Python alongside Kotlin (#noHate)

<!-- end_slide -->

<!-- column_layout: [1, 3, 1] -->
<!-- column: 1 -->
![image:width:100%](python-logo.png)

<!-- end_slide -->

# Python: Hello World

🙋🙋‍♀️🙋‍♂️i Who has written something in Python before?

<!-- end_slide -->

# Python: Hello World

<!-- column_layout: [3, 2] -->
<!-- column: 0 -->

My reasons
* Low WTFs per minute
* Runs everywhere (Linux, Mac, Windows, Android)
  * We ignore iOS 🫢
* Compilation at runtime

<!-- column: 1 -->

~~~ python +exec
def hello(name):
  print(f"Hello World, {name}!")

hello('Talent Arena')
~~~

<!-- end_slide -->

# Python: Hello YubiHSM

<!-- column_layout: [3, 2] -->
<!-- column: 0 -->

* Some libraries only exist in Python
* Example: YubiHSM
  * **H**ardware
  * **S**ecurity
  * **M**odule
  * Can encrypy/decrypt/sign/...

<!-- column: 1 -->

![image:width:100%](yubihsm.png)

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
/// hsm.disconnect()
~~~
~~~ python +exec
/// import sys
/// sys.path += ['android/app/src/main/python']
/// from PyHsm import PyHsm
/// hsm = PyHsm()
/// hsm.connect('http://localhost:12345')
/// hsm.locate_key(1337)
message = 'Hello TalentArena'
blob = hsm.encrypt(message.encode())
print(f'blob: {blob.hex()}')                        
/// hsm.disconnect()
~~~
~~~ python +exec
/// import sys
/// sys.path += ['android/app/src/main/python']
/// from PyHsm import PyHsm
/// hsm = PyHsm()
/// hsm.connect('http://localhost:12345')
/// hsm.locate_key(1337)
/// message = 'Hello TalentArena'
/// blob = hsm.encrypt(message.encode())
result = hsm.decrypt(blob)
print(result)
/// hsm.disconnect()
~~~
~~~ python +exec
/// import sys
/// sys.path += ['android/app/src/main/python']
/// from PyHsm import PyHsm
/// hsm = Hsm()
/// hsm.connect('http://localhost:12345')
hsm.disconnect()
~~~

<!-- end_slide -->

# Python on Android

## Termux

<!-- end_slide -->

# Python on Android: Termux

https://termux.org
*Install through 'F-Droid'*

* Runs a terminal in an App
* Usual \*nix tools
* Can install open source tools
* Python is OSS 🤯

<!-- end_slide -->

# Excurse: termux-gui & termux-api

* Plugins for termux
* native dialogs, ui,
* clipboard, camera,
* SMS, calls, contacts
* …

<!-- end_slide -->

# DEMO: termux in Android

~~~ bash +exec
/// /Users/Mario.Bodemann/Library/Android/sdk/emulator/emulator -no-snapshot @Pixel_9a
/// function run_emulator() { echo; }
run_emulator
~~~

<!-- pause -->

~~~ bash +exec
/// adb am start com.termux/com.termux.HomeActivity
/// alias install=echo
install termux
~~~

<!-- pause -->

~~~ bash +exec
/// function termux-dialog() { 
///   adb shell input text "termux-dialog $@"; 
/// }
termux-dialog -t hello
~~~

<!-- end_slide -->

# Termux: Interaction with Android app

<!-- end_slide -->

# Termux: Local Webserver

* Bridging from Python running in Termux to Android
* Python local Server on Android
  * Flask Server
  * YubiHsm for talking to hardware
* Android App
  * Jetpack Compose
  * Retrofit
  * Usual setup

<!-- end_slide -->

# Termux: Flask Webserver 🧪

* lightweight
* easy-to-use 
* web microframework

<!-- end_slide -->
# Termux: Flask Code

~~~ python
from flask import Flask
from flask import request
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
* Experiment with curl

~~~ bash 
echo "something"
~~~

<!-- end_slide -->

![image:width:85%](pyweb-curl.png)

<!-- end_slide -->

# The other 50%: Android HTTP Client

* "default" Android App
* MVVM
* Retrofit
* Kotlinx Serialization
* Coroutines

* No tests, because YOLO
{: .hidden }

<!-- end_slide -->

# {Abstract Class}

<!-- end_slide -->

# Retrofit Service

~~~ kotlin
interface PythonService {
    @POST("/")
    suspend fun getFraktures(
        @Body body: String
    ): List
}
~~~

<!-- end_slide -->

# Backend

~~~ kotlin
class PythonBackend {
  private val service = Retrofit
    // add converters etc.
    .create(PythonService::class.java)

  suspend fun requestFraktures(message: String) =
    service
      .getFraktures(message).map { 
        it.removeSurrounding("\"") 
      }
}
~~~

<!-- end_slide -->

# User Interface: View Model

~~~ kotlin
fun loadNewFraktures(message: String) {
  viewModelScope.launch {
    fraktures = backend
      .requestFraktures(
        message
      )
  }
}
~~~

<!-- end_slide -->

# Jetpack Compose

~~~ kotlin
LazyColumn {
  items(fraktures) { fraktur ->
    Card (
      Modifier.clickable {
        copyToClipboard(fraktur)
      }) {
      Box {
        Text(
          text = fraktur
        )
      }
    }
  }
}
~~~

<!-- end_slide -->

# Android Interop: Clipboard Manager

~~~ kotlin
val manager = getApplication()
  .getSystemService()

val clip = ClipData
  .newPlainText(
    "Fraktur", 
    fraktur
  )
  
manager?.setPrimaryClip(clip)
~~~

<!-- end_slide -->

# DEMO: Android calling Python Web

<!-- end_slide -->

# Sub Summary

good                        | improvements
----------------------------|---------
clean separation (work/ui)  | android:usesCleartextTraffic="true" 👀
flexible                    | manual python dependencies
native                      | 
fast                        | **developer and __user__ experience 🧐**  

<!-- end_slide -->

# Chaquopy

## Python Runtime Embedded in Android App

<!-- end_slide -->

# Chaquopy

> https://chaquo.com/

* embedding Python runtime in Android App 🤯
* Android -> Python **&&** Python -> Android 🤯
* *Wonderous 🤯*

<!-- end_slide -->

# Chakotay Dependencies

~~~ toml
// libs.versions.toml
[versions]
python = "16.1.0"

[plugins]
python = { id = "com.chaquo.python", version.ref = "python" }
~~~

~~~ gradle
// /build.gradle.kts
alias(libs.plugins.python) apply false

// /app/build.gradle.kts
alias(libs.plugins.python)
~~~

<!-- end_slide -->

# Configuration

~~~ gradle
// /app/build.gradle.kts
chaquopy {
    defaultConfig {
        pip {
            install("pystitch==1.0.0")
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

<!-- end_slide -->

# 'Bind' Python in Kotlin

~~~ kotlin
suspend fun requestFraktures(
  message: String
): List {
  val fraktur = python.getModule("fraktur")
  
  val result = fraktur.callAttr(
    "generate", 
    message, 
    "all"
  )

  val stringResult = result.toString()
  return stringResult.split("\n")
}
~~~

<!-- end_slide -->

# DEMO of embeded Python

// THINK ABOUT WIENERS
{: .hidden}

<!-- end_slide -->

# UseCase

## 🪡🧵 @ 🤖🐻 
## 📈
## 🔐🏒
## py only things

<!-- end_slide -->

# Summary

* [termux](https://termux.org)
  * unix like Terminal on the go
  * experiment with OSS software
* [WebServer](https://flask.palletsprojects.com/)
  * make your phone into a server
  * serving versus surfing 🏄
* [Embedding](https://chaquo.com/)
  * make your app speak Python
  * use all^1 of your Python libraries
  * nice separation of work and design

<!-- end_slide -->

# Thanks {: style="flex:1" } 

## Questions {: style="flex:1" }  

### Answers {: style="flex:1" }  

github.com/mariobodemann/talk-python-on-android




