# Sample prompts

The prompt that Motif writes for each sample design, with the screen sizes sentence. These are the ten designs that older installs still have in Feed, and that the tests use.

A test in `:data:design` keeps this file equal to what the app makes. Don't edit it by hand: change the wording in `data/design/assets/` and copy the new file that the test writes.

## Tidal Glass (`music_card_03`)

Design a music player card. Put it on a dark blue (#0E2A33) background with a large soft orange (#F2C38B) circle behind the card. The card surface is white (#FFFFFF), mostly see-through (14% opacity), with a strong background blur (24px), very rounded corners (32px) and comfortable padding (20px). Use a gradient from teal (#2FA8A0) to soft orange (#F2C38B) for the square album art. Set the title and subtitle in white (#FFFFFF) with a clean sans-serif font. Add a round teal (#2FA8A0) play button with a springy press animation. Keep the card at most 320px wide and centered on larger screens.

## Slow Harbor (`music_card_03`)

Design a music player card. Put it on a dark blue (#16213A) background with a large pale teal (#C0E0DE) circle behind the card. The card surface is white (#FFFFFF), mostly see-through (14% opacity), with a medium background blur (16px), very rounded corners (20px) and comfortable padding (20px). Use a gradient from soft blue (#7FA8D9) to pale teal (#C0E0DE) for the square album art. Set the title and subtitle in white (#FFFFFF) with a clean sans-serif font. Add a round soft blue (#7FA8D9) play button with a smooth press animation (260ms). Keep the card at most 320px wide and centered on larger screens.

## Paper Lantern (`music_card_03`)

Design a music player card. Put it on a dark brown (#3A1F1A) background with a large soft amber (#FFC857) circle behind the card. The card surface is white (#FFFFFF), mostly see-through (14% opacity), with no background blur, slightly rounded corners (12px) and comfortable padding (20px). Use a gradient from orange (#E0703C) to soft amber (#FFC857) for the square album art. Set the title and subtitle in white (#FFFFFF) with an elegant serif font. Add a round orange (#E0703C) play button with a springy press animation. Keep the card at most 320px wide and centered on larger screens.

## Velvet Signal (`music_card_03`)

Design a music player card. Put it on a dark purple (#2A0F2E) background with a large soft violet (#7A5CFF) circle behind the card. The card surface is pale purple (#F7D6FF), mostly see-through (18% opacity), with a strong background blur (32px), very rounded corners (40px) and generous padding (24px). Use a gradient from magenta (#C2409A) to soft violet (#7A5CFF) for the square album art. Set the title and subtitle in white (#FFF5FF) with a clean sans-serif font. Add a round magenta (#C2409A) play button with a springy press animation. Keep the card at most 320px wide and centered on larger screens.

## Quiet Orchard (`sampler_01`)

Design a sample card that shows a whole visual style. Put it on a pale green (#E9F0E1) background with a large soft orange (#E8A87C) circle behind the card. The card surface is white (#FFFDF7), semi-transparent (60% opacity), with a medium background blur (12px), very rounded corners (24px) and comfortable padding (20px). Give the card a hairline border (1px) in the text color. At the top, add a short bar that fades from deep green (#4C7A4F) to soft orange (#E8A87C). Set a bold title and two lines of body text in dark green (#1F2B1F) with an elegant serif font. Add three small soft orange (#E8A87C) dots and a full-width deep green (#4C7A4F) button with a springy press animation. Keep the card at most 320px wide and centered on larger screens.

## Amber Static (`sampler_01`)

Design a sample card that shows a whole visual style. Put it on a dark brown (#1A1410) background with a large bright orange (#FF5E3A) circle behind the card. The card surface is dark brown (#2A211A), semi-transparent (70% opacity), with a light background blur (8px), sharp corners and comfortable padding (16px). Give the card a thin border (2px) in the text color. At the top, add a short bar that fades from bright amber (#FFB000) to bright orange (#FF5E3A). Set a bold title and two lines of body text in cream (#FFE9C7) with a monospace font. Add three small bright orange (#FF5E3A) dots and a full-width bright amber (#FFB000) button with a plain, linear press animation (120ms). Keep the card at most 320px wide and centered on larger screens.

## Concrete Hour (`sampler_01`)

Design a sample card that shows a whole visual style. Put it on a light gray (#D9D4CC) background with a large bright red (#E63B2E) circle behind the card. The card surface is cream (#F2EFE9), fully solid, with no background blur, sharp corners and generous padding (24px). Give the card a thick border (4px) in the text color. At the top, add a short bar that fades from charcoal (#1A1A1A) to bright red (#E63B2E). Set a bold title and two lines of body text in black (#111111) with a monospace font. Add three small bright red (#E63B2E) dots and a full-width charcoal (#1A1A1A) button with a plain, linear press animation (100ms). Keep the card at most 320px wide and centered on larger screens.

## Sunday Market (`cta_button_01`)

Design a pair of call-to-action buttons, stacked and centered on a cream (#FFF1DC) background. The main button is filled with deep green (#2F6B4F) and has a small soft amber (#FFC857) dot before its label. The second button is white (#FFFFFF), fully solid, with its label in the text color, dark green (#22301F). Both buttons have very rounded corners (18px), a thin border (2px) in the text color, comfortable padding (18px) and an elegant serif font. Give each button a smooth press animation (180ms). Keep the buttons at most 320px wide and centered on larger screens.

## Night Shift (`cta_button_01`)

Design a pair of call-to-action buttons, stacked and centered on a dark blue (#10131C) background. The main button is filled with soft blue (#5B7CFA) and has a small soft teal (#7CF5D3) dot before its label. The second button is soft blue (#8FA3FF), mostly see-through (12% opacity), with its label in the text color, pale blue (#E6EAFF). Both buttons have slightly rounded corners (10px), a hairline border (1px) in the text color, comfortable padding (14px) and a monospace font. Give each button a plain, linear press animation (90ms). Keep the buttons at most 320px wide and centered on larger screens.

## Lemon Press (`cta_button_01`)

Design a pair of call-to-action buttons, stacked and centered on a cream (#FFFBE0) background. The main button is filled with bright yellow (#FFD60A) and has a small bright orange (#FF6B35) dot before its label. The second button is pale yellow (#FFF3A3), fully solid, with its label in the text color, dark brown (#2A2500). Both buttons have very rounded corners (40px), a thick border (3px) in the text color, comfortable padding (20px) and a clean sans-serif font. Give each button a springy press animation. Keep the buttons at most 320px wide and centered on larger screens.

## What the model is asked

The prompts with which Gemma arranges a design and remixes one. The two examples for an arranged design are drawn at random from the ready-made designs.

### The parts of a screen

```text
What is on a phone screen? Pick 2 or 3 parts to look at and 0 to 2 parts to touch, the most important one first. Pick only what this exact screen is about.

Parts to look at:
big: one huge number, time or word
versus: two sides with a number each
art: one large picture
item: rows with picture, title, detail and value
check: things to tick off
cells: a table with columns
lines: words of a song, a poem or steps
text: a paragraph to read
bars: a bar chart
curve: a line chart
ring: a circle with a percentage
progress: how far something is
chat: messages between two people
tags: a few short words
stars: a rating
Parts to touch:
keys: a grid of keys, with digits, letters or words
player: play and pause
choice: pick one of a few words
stepper: a number with minus and plus
days: a calendar
input: a field to type in
switch: on or off
slider: set a level
button: one main action

Screen: remote control for the TV
Look: item. Touch: keys, slider
Screen: the tide at a small beach
Look: big, curve, item. Touch: switch
Screen: a quiz question about whales
Look: art, text, progress. Touch: choice
Screen: things to pack for the lake
Look: check, progress. Touch: input
Screen: tickets for the opera tonight
Look: cells, art, big. Touch: button
Screen: my running week
Look: bars, big, item. Touch: none
Screen: a login screen for a plant shop
```

### A screen in Create, with the parts "text" and "input"

```text
You are a designer. Design one phone screen: a login screen for a plant shop

You write it as short lines of text. Each line is one block: "kind: value | value". The kinds you may use:
title: heading
label: small caption
text: one or two sentences to read
input: what to type, such as Your email   (one line for each field)
button: main action
link: second action

Write || between blocks to put them side by side. Start a line with > to put it on a panel.

First write "name:", a short name. Then "colors:", five colors #RRGGBB that fit the subject: a calm background, panels, buttons, a second color and texts. Then 6 to 9 lines with the blocks, text and input and button among them, the most important one first, then stop. Show the thing itself, not a text about it. Say nothing twice. Names, texts and numbers are invented, specific and agree with each other.

Example, a game with letters:
name: Letter Tiles
colors: #141414 #282828 #F2F2F2 #8C8C8C #F5F5F5
label: Round 4, 31 tiles left
big: 22 | Points for QUIZ
keys: Q | U | I | Z
keys: E | R | T | A
text: Grandma has the last S. She is smiling.
button: Play QUIZ
link: Swap two tiles

Example, writing a first novel:
name: Slow Novel
colors: #FBEFF5 #FFFFFF #8E7CC3 #F7B7C8 #33293F
label: Draft 3, nobody may see it
big: 1,204 | Words today
bars: 300 0 850 420 0 90 1204
text: The detective still has no name. She is starting to ask.
input: Write the next line
button: Save the draft

Now design one phone screen: a login screen for a plant shop
```

### A button in Feed

```text
You are a designer. Design one button: the release of a game

You write it as short lines of text. Each line is one block: "kind: value | value". The kinds you may use:
button: main action
link: second action
label: small caption

First write "name:", a short name. Then 1 or 2 lines with the blocks, then stop. Show the thing itself, not a text about it. Say nothing twice. Names, texts and numbers are invented, specific and agree with each other.

Example, a jacket on a cold day:
name: Zip Up
button: Zip it up
link: The bus is heated

Example, taking the pie out of the oven:
name: Oven Mitt
label: It smells done
button: Take out the pie

Now design one button: the release of a game
```

### A clock widget in Create

```text
You are a designer. Design one clock widget: a clock widget in pastel pink

It stands on the home screen of a phone. The app itself puts the time into it. You write:
name: a short name
colors: five colors #RRGGBB that fit the subject: a calm background, panels, buttons, a second color and texts
art: one emoji that fits the subject
label: a small caption, two or three words

Write only these lines, in this order, then stop. Never write a time, a date or a number.

Example, the time beside a piggy bank:
name: Piggy Time
colors: #14061F #280F3D #FF3D9A #2E6BFF #FDF2FF
art: 🐷
label: Time is free

Example, the time at a station:
name: Platform Clock
colors: #14161F #1F2330 #8FA3FF #D98BA0 #EDEFF7
art: 🧳
label: Local time

Now design one clock widget: a clock widget in pastel pink
```

### A quote widget in Create

```text
You are a designer. Design one quote widget: a widget with a new line about the sea each day

It stands on the home screen of a phone. The app itself puts one of your lines each day into it. You write:
name: a short name
colors: five colors #RRGGBB that fit the subject: a calm background, panels, buttons, a second color and texts
art: one emoji that fits the subject
label: a small caption, two or three words
title: a line to read, at most eight words   (seven of them, each new, in your own words, without names)

Write only these lines, in this order, then stop. Never write a time, a date or a number.

Example, what is said at a till:
name: Till Talk
colors: #14061F #280F3D #FF3D9A #2E6BFF #FDF2FF
art: 👛
label: Beside the till
title: The coin under the couch has seen things.
title: The receipt is longer than my arm.
title: A button got into the tip jar.
title: Nine coffee cards, and none of them is full.
title: The piggy bank rattles when nobody is near.
title: Three people paid. Four people ate.
title: The price tag cost more than the sticker.

Example, lines on the back of a postcard:
name: Roadside Lines
colors: #14161F #1F2330 #8FA3FF #D98BA0 #EDEFF7
art: 💌
label: Sent from the road
title: The suitcase had a better trip than we did.
title: We took the scenic route by mistake.
title: The hotel soap was the size of a stamp.
title: Ask for the station and you get a story.
title: The window seat looked out at a wing.
title: The map was right. The street had moved.
title: One sock stayed behind in every town.

Now design one quote widget: a widget with a new line about the sea each day
```

### A remix with one of the six wishes

```text
You are a designer. A UI design has to become: calmer
Its parts and texts stay. Only its look changes.

The look today: #1B1740 background, #FFFFFF panels, #6C5CE7 buttons, #FF8FB1 as second color, #FFFFFF text, sans font, corners 28 of 40, space 20 of 32, border 1 of 4.
To make it calmer, take each color of today and make it paler and less strong. Keep its hue. A dark background stays dark. Use a thin border or none, and more space.

Reply with "idea:", a few words about the new look. Then write only the lines that this wish changes, each one once:
corners: a number from 0 sharp to 40 round
space: a number from 8 tight to 32 airy
border: a number from 0 none to 4 thick
font: sans, serif or mono
colors: five colors #RRGGBB for background, panels, buttons, second color and text, in this order

Example for the wish "spooky":
idea: violet night and pumpkin light
corners: 4
colors: #120F1A #241D33 #FF7A1A #7C4DFF #F3EEFF

Example for the wish "thicker border":
idea: only a thicker border
border: 4

Now the wish is "calmer". Write the lines for a design that is clearly calmer:
```

### A remix with typed words

```text
You are a designer. A UI design has to become: like the sea in the morning
Its parts and texts stay. Only its look changes.

The look today: #1B1740 background, #FFFFFF panels, #6C5CE7 buttons, #FF8FB1 as second color, #FFFFFF text, sans font, corners 28 of 40, space 20 of 32, border 1 of 4.

Reply with "idea:", a few words about the new look. Then write only the lines that this wish changes, each one once:
corners: a number from 0 sharp to 40 round
space: a number from 8 tight to 32 airy
border: a number from 0 none to 4 thick
font: sans, serif or mono
colors: five colors #RRGGBB for background, panels, buttons, second color and text, in this order

Example for the wish "spooky":
idea: violet night and pumpkin light
corners: 4
colors: #120F1A #241D33 #FF7A1A #7C4DFF #F3EEFF

Example for the wish "thicker border":
idea: only a thicker border
border: 4

Now the wish is "like the sea in the morning". Write the lines for a design that is clearly like the sea in the morning:
```
