---
title: "Python on Android"
sub_title: How to and why should you?
author: Mario Bodemann
---

# (Disclaimer: _Mario Bodemann_)

* Android Developer Advocate @ Yubico
  * We do YubiKeys
  * Come talk to me afterwards for a chance to get one
* Ask me about 
  * FIDO 2 / WebAuthn 
  * Android Development
  * Building and sewing things
* I use Python alongside Kotlin (#noHate)

<!-- end_slide -->

![image:width:85%](python-logo.png)

<!-- end_slide -->

# Python: Hello World

* Low WTFs per minute
* Runs everywhere (Linux, Mac, Windows, Android)
  * We ignore iOS 🫢
* Compilation at runtime

~~~ python +exec
def hello(name):
  print(f"Hello World, {name}!")

hello('GDG Berlin Android')
~~~

<!-- end_slide -->

# Python: Hello scipy

~~~ python +exec
from scipy.signal import wiener
import matplotlib.pyplot as plt
import numpy as np

rng = np.random.default_rng()
img = rng.random((40, 40))

filtered_ = wiener(img, (5, 5))
f, (plot1, plot2) = plt.subplots(1, 2, label="🌭")
plot1.imshow(img)
plot2.imshow(filtered_)
plt.show()
~~~

<!-- end_slide -->

# Python: How I Use It

~~~ bash +exec
fraktur -m rainbow -b round -f caps -- Welcome!
~~~

<!-- end_slide -->

# Python: How I Use It 2

~~~ bash +exec
fraktur -f chess -- Welcome!
~~~

<!-- end_slide -->

# Python: How I Use It 2.1

~~~ bash +exec
fraktur -f slack -- Welcome!
~~~

<!-- end_slide -->

# Python on Android

<!-- end_slide -->

# Python on Android: termux

* termux is an Android app
  * https://termux.org
* Install through 'F-Droid'
* Runs a terminal
* Can install open source tools
* Python is OSS 🤯

<!-- end_slide -->

# termux-gui & termux-api

* Plugin for termux
* Gives access to Android
  * native dialogs, ui,
  * clipboard, camera,
  * SMS, calls, contacts
  * …

<!-- end_slide -->

# DEMO: termux in Android

~~~ termux
adb install f-droid.apk
~~~

~~~ termux
install termux
~~~

~~~ termux
termux-dialog -t hello
~~~


~~~ bash +exec
/Users/Mario.Bodemann/Library/Android/sdk/emulator/emulator -no-snapshot @Pixel_9a
~~~

<!-- end_slide -->

# termux-gui in python

* using _subprocess_ library
* calling termux-gui binaries

~~~ python
import subprocess

r = subprocess.run(
    ["termux-dialog", "-t", "hello"],
    capture_output=True
)

print(r.stdout.decode())
~~~

<!-- end_slide -->

# termux: Fraktur

~~~ python
import sys
sys.path += ['/data/data/com.termux/files/home/s9s']

import fraktur
options = fraktur.generate(
    'Hello GDG Berlin Android',
    font='all'
).splitlines()

print(options)
~~~

<!-- end_slide -->

# Fraktur: Show Options to User

~~~ python
import subprocess
proc = subprocess.run(
    [
        "termux-dialog", 
        "sheet", 
        "-t", "Frakturize?", 
        "-v", f"{options}"
    ],
    capture_output=True
)

print(proc.stdout.decode())
~~~

<!-- end_slide -->

# Fraktur: Copy Answer to Clipboard

~~~ python
import json
response = json.loads(
    proc.stdout
)

subprocess.run([
    "termux-clipboard-set", 
    response["text"]
])
~~~

<!-- end_slide -->

# 🎉

<!-- end_slide -->

# Sub Summary

* termux with Python
  * Python can call fraktur
  * Python can call termux
  * termux can do Android
* Ergo
  * **Python Fraktur can interact with Android**

<!-- end_slide -->

# termux 2.0

<!-- end_slide -->

# Current approach

* Bridging from Python to termux to Android
* Limited UI flexibility
* Brittle 
  * Android updates, breaking termux?
  * termux updates, breaking ui scripts?
* installation for users?

<!-- end_slide -->

# termux Python Web Android App

* Python Web
  * Flask
  * Fraktur
* Android UI
  * Jetpack Compose
  * Retrofit

<!-- end_slide -->

# termux Web: Flask 🧪

* lightweight
* easy-to-use 
* web microframework

~~~ bash
pip install flask
~~~

<!-- end_slide -->

# Import Flask and create a server

~~~ python
from flask import Flask
app = Flask('Fraktur.Server')

@app.post('/')
def hello():
  # see next slide

app.run()
~~~

<!-- end_slide -->

# Call *fraktur* as POST

~~~ python
message = request.get_data().decode()

return fraktur.generate(
    message, 
    font='all'
).splitlines()
~~~

<!-- end_slide -->

# DEMO: *Flask server on Android*

* test webserver
* should return list of messages
* but formated through _fraktur_

~~~ bash 
curl 127.0.0.1:5000 -d 'Hello World 3.14' | jq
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




