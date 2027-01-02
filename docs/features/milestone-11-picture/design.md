# Picture to design: design

Status: Approved on 2 January 2027

Source: throwaway pictures from Motif's own code, `evidence/1-flow.png`, `2-colors.png` and `3-iphone.png`, only on the developer's Mac. What Gemma finds there, and the finished design, are examples written by hand. The screens of iOS in `3-iphone.png` are sketches. All of them show Create before Milestone 12, whose chips replace the tiles.

## Feel

- The picture is one more way to say a wish, not a new place. Create keeps its layout, its chips and its steps.
- The user sees what Motif took from the picture, and can change it.
- One calm sentence about privacy, where the picture is.

## Screens

**Text box of Create**

- A round button with a picture icon at the lower left, before "0/300". It is off while Motif works.
- With a picture: a copy of 96 dp with rounded corners above the text, a close button on it, and one sentence beside it. The examples below the box go away.
- In landscape and with the keyboard open, the copy is 48 dp and the sentence goes away, so that the text keeps two lines.

**Menu:** two rows, each with an icon, below the button. Without a camera there is no menu, and the button opens the photo picker at once.

**Small sheet of Motif in the share sheet of iPhone:** the name and "Done" at the top, the picture with 132 dp, one line and two short sentences. It saves at once, without a second tap. It uses the font of iOS, and its colors are those of Motif in light and dark.

**Chips:** the line above them says "picture" instead of "words" when there are no words. The chip "Colors" shows the picked colors as a small palette.

**Chooser of Colors:** "From the picture" comes first, before "Warm".

**Panel at the bottom:** the steps, errors and "Cancel" of today.

## Interactions

| What the user does | What happens |
|---|---|
| Picks, takes or shares a picture | The copy appears with the usual fade. The text keeps its words |
| Adds a second picture | It replaces the first one |
| Taps the close button | The copy goes away. Chips that came from it are empty again |
| Taps "Make it" without words | Only possible with a picture and a Gemma model |
| Taps "Cancel" | Picture and words stay |
| Shares a picture while Motif makes a design | The running request ends as with "Cancel", and the new picture is shown |
| Opens Motif after sharing on iPhone | Create comes to the front with the picture, wherever the user was before. Back returns there |
| Taps "Don't Allow" for the camera | One message. The next tap on "Take a picture" shows it again, because iOS asks only once |

## Text

| Where | Words |
|---|---|
| Picture button, for TalkBack | Add a picture |
| Menu | Choose a picture, Take a picture |
| Beside the copy | Only this phone sees it, and Motif doesn't keep it. |
| Beside the copy, small model | This model takes only the colors. Say in words what to make. |
| Empty text box with a picture | Add words, or leave it empty |
| Above the chips | What Motif finds in your picture, What Motif found in your picture |
| Step | Looking at your picture |
| Colors | From the picture |
| Picture can't be opened | Motif can't open this picture |
| Close button, for TalkBack | Remove the picture |
| Question for the camera, iPhone | Motif takes the colors and the idea of a design from your picture. Motif doesn't keep it. |
| Camera not allowed, iPhone | Motif may not use the camera. You can allow it in the Settings of the iPhone. |
| Small sheet, iPhone | Your picture is ready in Motif. Open Motif to make a design from it. Motif then deletes this copy. |
| Small sheet, no picture | Motif can't open this picture |

## Accessibility

- The copy is read as "Your picture". Motif doesn't describe it, because what Gemma finds is in the chips.
- The picked colors have no names. TalkBack reads "Colors, From the picture".

## Open points

None.
