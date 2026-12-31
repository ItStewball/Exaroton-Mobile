# Exaroton Mobile

#### A simple application designed to let your friends launch your server without them ever needing to touch the web

This application was designed in the span of 2 days, with some assistance with Google Antigravity (Android Studio's built-in coding agent)

The goal of this project was to allow you to give a compiled version of this app to your friends for them to launch without ever needing to input or modify anything besides clicking a button

---
## Why is there no app to download from this page?
Well unfortunately to upload the app here I would need to include an API key and a Server ID, both of which I would like to keep private

So instead, you can follow the steps below on how to build this project yourself

---
## Getting started
Upon opening the project you will first need to pass two essential items, an API key and a server ID

### Getting API Key
Go to [Exaroton's Website to get your API key](https://exaroton.com/account/api-keys/), if you don't have one, you can create one

I added the following permissions to my key to get full functionality

- Account/Account
- All Servers/Start
- All Servers/Stop/Restart
- All Servers/Players

(Good practice is to make the API key expire after a set period, usually after a year)

You can also give more permissions if you want to , but I would limit the API key just in case it gets exposed

### Getting Server ID

This is very straightforward, on the web go to [your server selection page](https://exaroton.com/servers/) and select the server you want to use

Once selected, copy the random selection of characters at the end of your url, that is the ID

**(Just make sure you don't take and forward slashes in the url)**

---
## Importing into the project
Once you have the 2 items copied you can now make your apikeys file and import the desired values into that file

### Creating the apikeys file

if you're viewing the project inside of Android Studio, you may need to change the project view from 'Android' to 'Project'

This will allow you to see the file called "_apikeys.properties.default_"

**Duplicate this file and rename it to "apikeys.properties"**

Once duplicated, insert your values exactly over the dummy text which is in ALL CAPS and has UNDERLINES_INSTEAD_OF_SPACES

---
## Running the project
By this point the project should be good to go, assemble the project (CTRL + 9 in android studio) and then build the project


# Enjoy!

