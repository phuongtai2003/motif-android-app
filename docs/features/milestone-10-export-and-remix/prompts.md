# Milestone 10: what Gemma is asked

Status: Approved

The texts that were tried with Gemma 4 E2B on 1 January 2027. Parts 3 and 5 start from them.

## Remix

`{today}` is one sentence about the look: "#FFF4EC background, #FFFFFF panels, #C8452B buttons, #F2A541 as second color, #2B1712 text, sans font, corners 10 of 40, space 24 of 32, border 1 of 4".

```
You are a designer. A UI design has to become: {wish}
Its parts and texts stay. Only its look changes.

The look today: {today}.
{meaning}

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

Now the wish is "{wish}". Write the lines for a design that is clearly {wish}:
```

`{meaning}` is one sentence for each of the six wishes, also when one of these words is typed. Any other typed wish has no such line.

| Wish | `{meaning}` |
|---|---|
| calmer | To make it calmer, take each color of today and make it paler and less strong. Keep its hue. A dark background stays dark. Use a thin border or none, and more space. |
| warmer | To make it warmer, move each color of today toward red, orange and yellow. A dark background stays dark. Only the colors change. |
| darker | To make it darker, use a dark background, darker panels and light text. Keep the hues of today. Only the colors change. |
| lighter | To make it lighter, use a bright background, bright panels and dark text. Keep the hues of today. Only the colors change. |
| bolder | To make it bolder, take each color of today and make it purer and stronger. A dark background stays dark. Use a thick border. |
| more playful | To make it more playful, use happy colors that differ strongly from each other, and round corners. |

What mattered: in the first wordings Gemma repeated the look of today or copied the example. It stopped when three things changed together: the wish stands at the start and again at the end, only changed lines are asked for, and there are two examples, one that changes much and one that changes a single line.

## Reading a guess

```
Read how someone describes a UI design: "{guess}"

Answer with these five lines. Copy the words of the description exactly, in their own language, then "=" and what they mean. Write "not said" when the description does not say it. Never guess.
type: screen, card, button, input, toggle, navigation, list, chart, loader, date picker or empty state
colors: the words of each color = its #RRGGBB
font: the words about the letters = serif, sans or mono
shape: the words about the shape = sharp corners, round corners, tight space, airy space, thin border or thick border
parts: the words of each part = one of this list: heading, text, caption, big number, two sides, song lines, picture, list, checklist, table, tags, chat, bar chart, line chart, ring, progress bar, play button, stars, button, text button, text field, switch, slider, stepper, keypad, choices, calendar, menu bar, loading dots

Example. "sushi prices on a dark red page, letters like on an old typewriter, thin lines around everything"
type: page = screen
colors: dark red = #7F1D1D
font: letters like on an old typewriter = mono
shape: thin lines around everything = thin border
parts: prices = list

Example. "nút màu xanh lá, chữ trắng"
type: nút = button
colors: xanh lá = #22C55E; trắng = #FFFFFF
font: not said
shape: not said
parts: nút = button

Now read: "{guess}"
```

What mattered:

- An answer copies the words it stands for. Code drops it when those words aren't in the guess, because Gemma invents details.
- The colors stand in one line, because Gemma mixes up their roles.
- "sans" is ignored. Each time Gemma invented a font, it was that one.
- The second example is Vietnamese, so that guesses in other languages keep their own words in the answer. It helped a little.
- Asking with the details of the design in the prompt invented 48 of them in 24 guesses.

Tried on 1 January 2027 with Gemma 4 E2B on a computer: about 400 tokens in, 54 out on average and 99 at most.
