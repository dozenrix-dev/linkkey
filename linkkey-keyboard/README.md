# LinkKey keyboard

android/   the keyboard app (Kotlin, Google ML Kit offline translation)
website/   download page (index.html + netlify.toml)
.github/   cloud build, so you do not need Android Studio on your PC

## 1. Build the APK in the cloud (free)
Create an empty repo on github.com first, then:
    cd linkkey-keyboard
    git init && git add . && git commit -m "LinkKey"
    git branch -M main
    git remote add origin https://github.com/YOURNAME/linkkey.git
    git push -u origin main
Open the repo > Actions > Build APK. When it is green, download the artifact
LinkKey-apk, unzip it, and rename the file to linkkey.apk.

## 2. Put it on the website
Copy linkkey.apk into the website folder.

## 3. Deploy on Netlify
    npm i -g netlify-cli
    netlify login
    cd website
    netlify deploy --prod --dir=.
