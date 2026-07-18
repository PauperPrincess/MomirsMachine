
# Momir's Machine
An Android app to play Momir in paper with very little setup. Is this the best mom machine? Probably not, but it's fun and fast to setup.

## Hardware List
To complete this "project" (Generous definition of project there...) you'll need a few things

- An android phone.  
	 - Any android phone should work, as long as you have the ability to download APKs from non trusted sources and to connect to bluetooth. I'm using an old Samsung Galaxy A01 as a dedicated phone for this.
- A Canon Ivy 2.
	- The Canon Ivy 2 is a small ZINK paper which the lovely dtgreen already reverse engineered for me. It prints on 2x3 ZINK paper, which is smaller than a magic card, but still readable. I wanted to use a bigger machine, but they were all much bigger to carry around, this fits within an academic deckbox or a fat pack. This might work with other ZINK printers, but I haven't tested it. @PauperPrincess on discord if you test it. (Or for any bugs)
- 2x3 ZINK paper. 
	- A standard game of Momir produces about 20 creatures. The Official Canon paper comes in 100 for $49, and 50 for $29.  These are fair enough prices, but look around, you can probably find better deals. They are sticky backed, so feel free to stick up a Momir hall of Fame (or a Hall of Shame)
- Wifi or Data.
	- The app connects directly to the scryfall API. This has two benefits. Cards are updated as soon as they are in scryfall, so you can pull Enlightened Confidant right now (And it's a Momir Power House jsyk). It also means that you don't have to have a repository of every card downloaded onto your phone. The downside is that it needs to connect 
- 2 Decks of 60 basic lands.
	- Momir has many deck building options (This is a lie), here are some of the classics
	- 12 of each land
	- 20 mountains and swamps, 8 forests, 6 plains and islands.

## Setup Guide
Setup is very simple.

1. Setup the Ivy 2.
	1. Unbox the Ivy 2
	2. Connect it via bluetooth to your phone
	3. Slide down as the arrow presents. Open the booster pack of included paper (Here's hoping for a mythic), and insert the pack, putting the blue sheet into the device
2. Download the App
	1. Navigate to the Github directory you are in on your phone. Maybe I'll make a website or a YouTube video, It's been a while since I've made a website.
	2. Download the APK file
	3. Attempt to open the APK file
		- If this is your first time installing an APK file from somewhere other than the App Store, you might get a notification that it's blocking you. It'll take you into settifngs. From there allow installation from your web browser of choice and files
	4. When you install it, you will get a message saying that the developer could not be trusted. Select more details and install anyways
	5. Launch the App
3. Inside the app, click "Connect IVY 2"
4. Select your IVY 2 from the menu

## How to use the App
Usage is meant to be fool proof, such that you could hand the phone to a friend and let them play without needing to ask a question

Simply select your mana value using the + and - Buttons, then press "ACTIVATE THE MACHINE". It should automatically print. Be patient, between the IVY 2's print time and the time to transfer, it takes about a minute. Hang back and dream up the card you want.

## FAQ

Q: "Does this work with INSERT PRINTER HERE"

- A. I don't know. For safety reasons, the code doesn't allow connection with non IVY printers. If you want to test a printer out, 		compile a custom version, go to line 180 in "MainActivity.kt" and comment it out. If you don't know how to do so, that's called a stop gap



Q: "I'm getting an error "Scryfall returned ..."
	
- A: This means that a lot of people are using my app, probably all at once (Yay me). The easy fix is to try again later. The leet HAXOR strategy (Do people still say that?) Is to open the source code, and change Line 47 of "MainActivity.kt" Private Val APIKEY = "MOMIRVIGBASIC" to something cool. Scryfall tracks the key and the IP. changing that will reduce this error.



Q: "You're so hot and awesome and smart"
	
- A: That's not a question and you're lying.



Q: "What's Momir Basic"
	
- A: Why are you reading this? Watch [Rhystic Studies's Video](https://www.youtube.com/watch?v=UA_lhvMBj6c) He's a member of team basilisk.



Q: "I have a question not listed here!"
	
- A: Please reach out to me via Discord (@PauperPrincess)



Q: "What's your favorite color combo?"
	
- A: it's a hard pick between Esper, Dimir, and Azorious. 



Q: "I want to help out, add support for XYZ"
	
- A: That's great. Feel free to fork this repo. If you make something really cool, send it to me. I want to keep this somewhat feature light.



Q: "Do you have any plans to edit this?"
	
- A: Yes. One thing I want to do is add support for alternate momir modes. What if you were motoring for instants, or sorceries. What if it were only universes beyond cards? Only Common Cards? Only Blue Cards? I think the easiest way to go about doing this is to add a settings menu. But ummm.... I don't know how to do that (,,>﹏<,,). I'm new to app development as a whole and it took me a while to make this interface so fancy WWWW.



Q: "Tell us some more about you!"
	
- A: I'm Pauper Princess, I'm a trans woman and an aspiring law student (Not CS, astonishing right?) but I've been coding since I was young. I'm alright at it, but I could never do the sort of reverse engineering I relied on for this project. I'm a big magic the gathering fan. My top 3 favorite commanders are Alandra, Sky Dreamer; Mirko, obsessive theorist; and Tymna Kraum (I'm a dirty CEDH player). I'm a lover of draft, pauper, sealed, and all sorts of wacky formats. (Anyone up for some Booster Blitz?)
