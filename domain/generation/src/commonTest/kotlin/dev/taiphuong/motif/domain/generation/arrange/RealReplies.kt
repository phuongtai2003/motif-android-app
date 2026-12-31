package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType

internal class RealReply(val type: ComponentType, val text: String, val outputTokens: Int, val reply: String)

internal val firstScreens = listOf(
    RealReply(
        ComponentType.SCREEN,
        "a login screen for a plant shop",
        outputTokens = 116,
        """
name: Green Sprout Login
colors: #A3E063 #FFFFFF #228B22 #8FBC8F #38761D
label: Welcome Back
title: Plant Paradise Login
item: 🌱 | Username | Enter your email or username
input: Username | Enter your ID
item: 🌿 | Password | Your secret code
input: Password | Enter your password
progress: 85 | Progress bar | 85% complete
text: Grow your garden today!
button: Log In
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a boarding pass for a night flight to Tokyo",
        outputTokens = 166,
        """
name: Tokyo Night Flight
colors: #1A2B4D #E0F7FA #FF6B6B #FFEB3B #FFFFFF #5D4037
title: Flight to Tokyo
big: B789-2024 | Departure
text: Prepare for your journey to the vibrant city of Tokyo.
button: Select Seat
item: ✈️ | Flight SU701 | Departure: 21:45
item: 🛬 | Gate A5 | Boarding: 21:20
item: 💺 | Seat 12A | Class: Business
item: 🛂 | Passport Exp: Oct 2025 | Status: Valid
link: View Itinerary
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "control panel for my aquarium",
        outputTokens = 181,
        """
name: Coral Reef Watch
colors: #003366 #008080 #FFD700 #1E90FF #000000
label: System Status
title: Aquarium Health
bars: 8 7 5 9 6 4 8
> main: 92% | Optimal Water Temp || main: 7:30 || Daily temp
item: 🐠 | Bioluminescence | high activity detected | 85%
item: 🌿 | Algae Bloom | mild growth noted | 15%
item: 💧 | Water Quality | pH stable | 7.2
item: 🐟 | Fish Count | 14 species present | 3
switch: Filter Flow | on
progress: 65% | Filtration Rate | Optimized for nutrient cycling
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a chess clock for two players",
        outputTokens = 88,
        """
name: Chess Duel
colors: #4B0082 #228B22 #FFD700 #1A1A1A #ADD8E6
title: Game Time
big: 120:00 | For Player 1
bars: 10 10 8 8 6 6 4
button: Start Clock
link: Reset Game
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "step 3 of a ramen recipe with a timer",
        outputTokens = 214,
        """
name: Tonkotsu Simmer
colors: #F3E5AB #FFFACD #8B4513 #D2B48C #A0522D
label: Step 3: Simmering Broth
title: Build the rich base
lines: Heat water | Simmer for 30 min | Add pork bones
progress: 65 | 3 of 5 steps done | Soon, rich flavor
stepper: Simmer Time | 30 minutes
nav: 🍜 Recipe | 🥣 Ingredients | ✅ Next

>
> ---
> (Simulated Screen Layout)

# Tonkotsu Simmer

**Step 3: Build the rich base**

**Heat water** | Simmer for 30 min | Add pork bones

**Simmer Time** | 30 minutes

**Progress:** 65 | 3 of 5 steps done | Soon, rich flavor

**Navigation:** 🍜 Recipe | 🥣 Ingredients | ✅ Next
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a tarot card reading",
        outputTokens = 125,
        """
name: The Oracle's Insight
colors: #1A1A1A #3A2A2A #FFD700 #8B4513 #E6E6FA
art: ✨
title: Current Energy Flow
item: 🔮 | Insight | Clarity | Deep focus
item: 🌙 | Shadow Work | Acceptance | Inner peace
item: 🗝️ | Hidden Path | Choice | Action now
> main: 9/10 | To Receive Guidance || main: 5 min | Reflection time
button: Begin Reading
link: Explore Past Reads
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "cockpit of a small spaceship",
        outputTokens = 164,
        """
name: Starship Pilot
colors: #0D1B2A #1E3A8A #3B82F6 #F97316 #EC4899
title: Navigation View
big: 342 | Velocity: 45.2 kph
bars: 15 22 18 30 25 19 16
text: Entering Sector Gamma-7. Atmospheric density rising rapidly.
item: 🛰️ | Thrusters | Online | 98%
item: 🚀 | Fuel Level | Critical | 12.5%
item: 🧭 | Target Lock | Verified | True
item: 💡 | Warning | Minor | Low
link: Engage Jump Sequence
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "karaoke lyrics while the song plays",
        outputTokens = 163,
        """
name: Anthem Chorus
colors: #2D3A78 #E0F7FA #FFFFFF #00A896 #FFEB3B
label: Karaoke, Song 3 of 15
title: We Rise Again
lines: Hear the drum beat start to climb | Feel the energy ignite | We break the chains and claim our time
lines: This is the moment we ignite | We own the night with all our might | Shining bright, we claim our light
player: 78 | 0:45 | 2:15
progress: 60% | 1.35 | 3:20
tags: Uplifting | High Energy | Key of C#
button: Sing Along
link: Share this moment
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "buttons inside an elevator",
        outputTokens = 163,
        """
name: Elevator Controls
colors: #3A3A3A #1A1A1A #4CAF50 #FF9800 #E0E0E0
label: Floor 12 | Destination: Penthouse
title: Elevator Status
keys: ▲ | ▼
keys: M | G
keys: E | L
button: Go Up
link: Adjust floor level

> progress: 20 | 10% open | 90% closed
label: Current location: 5th Floor
title: Destination: Penthouse Suite
keys: 10 | 11 | 12
keys: A | B | C
keys: X | Y | Z
button: Select Floor
link: View floor map
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "weather on Mars",
        outputTokens = 141,
        """
name: Martian Day
colors: #E57373 #B79594 #4DB6AC #F5F5F5 #212121
title: Solar Flux Level
big: 450 | Peak Intensity
bars: 250 | 180 | 120 | 80 | 40 | 20
label: Atmospheric Pressure
progress: 100 | Stable | Low Volatility
cells: Temp | Surface Temp | Temp Gradient
cells: Oxygen | CO2 | O3
stepper: Radiation
button: Monitor Conditions
link: View Long-Term Forecast
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "departure board of a train station",
        outputTokens = 132,
        """
name: Grand Central Express
colors: #3B5998 #FFFFFF #A9B7C8 #708090 #2E3A44
label: Next Departure
title: Northbound to Empire State
item: 🚆 | 10:15 AM | Union Square | 35 min
item: 🚆 | 10:40 AM | Boston | 1h 45m
> big: 10:15 AM | Union Square || big: 35 min | Boarding in
button: View Platform Map
link: Check Delay Status
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "profile of my dog Biscuit",
        outputTokens = 154,
        """
name: Biscuit Portrait
colors: #FFD700 #A8DADC #2A5298 #FF7A6D #5F9EA0
art: 🐶
title: Biscuit's Daily Vibe
text: A happy soul with big eyes. Ready for adventure at any moment.
item: 🐾 | Morning stretch | very energetic | high focus
item: 🦴 | Breakfast time | extra enthusiastic | loud chewing
item: ☀️ | Playtime blast | chasing sunbeams | nonstop joy
item: 😴 | Nap time secret | deep, peaceful sleep | very cuddly
item: 🎾 | Toy obsession | loves the bright red ball | high play drive
link: See recent photos
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a calculator",
        outputTokens = 110,
        """
name: Simple Calc
colors: #007AFF #FFFFFF #34C759 #FFC300 #121212
title: Basic Calculator
big: 42 | Input Value
text: Ready for your calculation
cells: Op1 | * | =
keys: 1 | 2 | 3
keys: + | - | %
keys: / | = | =
progress: 100 | Calculation Complete | 0/0
button: Clear
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "menu of a taco truck",
        outputTokens = 151,
        """
name: Taco Fiesta
colors: #F48FB1 #FFC107 #33691E #004D99 #FFFFFF
label: Order Now
title: Custom Taco Builder
item: 🌮 | Taco Type | Al Pastor | Spicy | 15
item: 🌶️ | Heat Level | Medium | Balanced | 50
item: 🧀 | Cheese | Cotija | Authentic | 1
item: 🥑 | Avocado | Ripe | Creamy | 3
item: 🌿 | Toppings | Cilantro | Onions | 1
text: Build your perfect taco with fresh, vibrant ingredients.
button: Place Order
link: View Menu
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "how I slept last night",
        outputTokens = 145,
        """
name: Sleep Log
colors: #0A192F #1A237E #37474F #5C6BC0 #E0F7FA
title: Last Night's Sleep
big: 7 | Sleep Duration
text: Feeling rested but slightly tired. Dreams were surprisingly vivid tonight.
item: 😴 | Bedtime | 11:45 PM | Completed
item: 🌡️ | Temp | 68.2°F | Cool
item: 💤 | Deep Sleep | 45 minutes | Quality
item: ☕ | Caffeine | 1 cup | Evening
button: Log Sleep
link: View History
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "vote for the best pizza topping",
        outputTokens = 99,
        """
name: Pizza Poll
colors: #E67E22 #F39C12 #2C3E50 #FFFFFF #ECF0F1
title: Best Topping?
choice: Pepperoni | Mushroom | Pineapple
big: 1 | Pepperoni: 45%
keys: 2 | Mushroom: 35%
keys: 3 | Pineapple: 20%
button: Vote Now
link: View Results
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "chat with my grandma about her garden",
        outputTokens = 120,
        """
name: Grandma's Garden Chat
colors: #4CAF50 #8BC34A #FFD700 #FF8A60 #2E7D32
title: Thinking of your garden
label: Garden Update
them: Those tomatoes are finally ripening, dear!
me: They look so healthy! How is the roses doing?
them: The climbing roses are blooming early this year. A lovely surprise!
me: I hope the soil is still rich enough for next season.
button: Send a picture
link: View garden photos
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a museum audio guide in front of a painting",
        outputTokens = 158,
        """
name: Sunset Serenity
colors: #FFD700 #8B4513 #228B22 #FF69B4 #F5F5F5
label: Impressionist Landscape, Oil on Canvas
title: Monet's Meadow
item: 🌅 | Monet's Meadow | Foreground | 10:30 AM
item: 🌊 | Reflection | Water surface | Ongoing
item: 🌳 | Cypress Tree | Midground | Sunlight filtering | 14
item: 🎨 | Artist's Palette | Details | Medium | Oil
> progress: 65 | 3 of 5 locations visited | 2 are late
button: Hear the scene
link: View high-res image
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "split the bill with four friends",
        outputTokens = 131,
        """
name: Splitter Squad
colors: #1E90FF #FFFFFF #FFD700 #FFA07A #4B0082
label: Group Dinner Split
title: Dinner Debt Tracker
> big: $124.50 | Total Bill
> cells: Alice | Ben | Chloe | David
> cells: $31.13 | $28.50 | $30.00 | $34.87
> progress: 65 | Alice paid most | 30% share pending
button: Finalize Split
link: Edit shares
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a scoreboard for a school basketball game",
        outputTokens = 108,
        """
name: Hoops Scoreboard
colors: #004D99 #F1C40F #FFFFFF #000000 #E63946
title: Game Status
big: 98 | Points - Home
label: Time remaining | 1:15
cells: Team A | 35 | 45 | 12
cells: Team B | 22 | 28 | 8
button: Restart Game
link: View Stats
""",
    ),
)

internal val moreScreens = listOf(
    RealReply(
        ComponentType.SCREEN,
        "a login screen for a plant shop",
        outputTokens = 109,
        """
name: Verdant Bloom
colors: #E0F2F1 #4CAF50 #81C784 #69F0AE #388E3C
label: Welcome to Green Haven
title: Cultivate Your Calm
text: Discover rare and vibrant plants, all curated for your home sanctuary.
input: Username | Enter your earthy name
input: Password | Secure your garden
button: Enter Sanctuary

nav: 🌿 Plants | 💧 Care Guide | 🛍️ Shop Now
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "the weather on Mars",
        outputTokens = 167,
        """
name: Ares View
colors: #B3E5FC #4FC3F7 #81C784 #FFCDD2 #F5F5F5
label: Sol Cycle 38
title: Martian Atmosphere Analysis
bars: 12 15 18 10 8 5 3
> big: 0.3 | CO2 Concentration
item: ☀️ | Surface Brightness | Stable
item: 🌡️ | Surface Temp | -62°C
item: 💨 | Wind Velocity | 5 m/s
item: 💧 | Moisture Level | 0.001%
item: 🪐 | Solar Flux | 2.1 AU
button: Download Data Pack
link: View Geological Maps
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a parking meter",
        outputTokens = 176,
        """
name: ParkWise Meter
colors: #A9CCE3 #FFFFFF #2C3E50 #1ABC9C #F39C12
label: Zone B, Start Time: 14:30
title: Current Rate Display
item: ⚡ | Current Rate | Hourly | $2.50
item: ⏰ | Time Remaining | 13:45 | 08 minutes
big: $2.50 | To Pay || big: 08 | Time Left
slider: Parking Duration | 60 min

> title: Payment Options
item: 💳 | Credit Card | Accepted | Yes
item: 💰 | Cash | Acceptable | Yes
item: 📱 | Mobile Pay | Link to App | Yes

button: Pay Now
link: View Parking Map
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a meditation timer",
        outputTokens = 210,
        """
name: Serene Focus
colors: #E0F7FA #B2EBF2 #009688 #004D40 #E0F7FA
progress: 25 | 25% | 3 minutes remaining
title: Deep Breath Anchor
label: Find your stillness
progress: 25 | 25% | 3 minutes remaining
stepper: Breath | 4
text: Inhale slowly. Exhale completely.
progress: 50 | 50% | 1 minute 30s remaining
stepper: Focus | 1
text: Notice the feeling of your breath moving in and out.
progress: 75 | 75% | 45 sec remaining
stepper: Presence | 2
text: Let go of thoughts that arise. Return to the inhale.
title: Stillness Achieved
text: You are present. This moment is yours.
button: Start New Session
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a currency converter",
        outputTokens = 144,
        """
name: World Exchange
colors: #B2EBF2 #FFFFFF #0272C9 #81D4FA #2196F3
label: Global rate feed
title: Convert currencies instantly
> big: 1.2567 | USD to EUR || big: 95.78 | 1 USD to EUR
input: Enter amount to convert
input: From currency code (e.g., USD)
input: To currency code (e.g., EUR)
> big: 125.67 | Result || big: 95.78 | Exchange rate
button: Convert
link: View history
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a quiz about planets",
        outputTokens = 220,
        """
> name: Astro Quiz
> colors: #1E2731 #4A698C #F0EBE4 #C75B40 #8B276B
> art: 🪐
> title: Planetary Explorer
> progress: 15% | Start | Question 1
> label: Welcome to the Cosmic Journey
> text: Test your knowledge of the solar system! Click to begin your adventure.
> choice: Mercury | Venus | Earth
> ||
> label: Question 1 of 10
> art: ☄️
> text: Which planet is known as the "Red Planet"?
> choice: Mars | Jupiter | Saturn
> ||
> progress: 35% | 10% Left | 35% Right
> label: Question 2 of 10
> art: 💧
> text: What is the hottest planet in our solar system?
> choice: Mercury | Venus | Earth
> ||
> progress:""" + " ",
    ),
    RealReply(
        ComponentType.SCREEN,
        "watering reminders for my plants",
        outputTokens = 133,
        """
name: Plant Sip
colors: #B2D8EE #FFFFFF #4CAF50 #2196F3 #FF9800
title: Plant Watering
> item: 💧 | Ferns | Need water now | 15 min
> item: 🌵 | Cactus | Last watered | 3 days
> item: 🌿 | Basil | Next watering | 4 days
> switch: Active reminders | on
> item: 🌸 | Rose | Last watered | 8 days
> item: 🌿 | Succulent | Needs attention | 6 days
> switch: Silence notifications | off
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a guitar tuner",
        outputTokens = 152,
        """
name: Tone Weaver
colors: #004D40 #00838F #E0F7FA #B2DFDB #009688
label: Tuning Status | Ready
title: Pitch Calibration
> big: 42.12 | Current Pitch | Center
> curve: 4 3 2 1 0 1 2 3 4 5
> slider: 45% | Frequency adjustment
> big: 42.00 | Target Frequency | Locked
> curve: 4 3 2 1 0 1 2 3 4 5
> label: Tuning in progress
button: Fine Tune
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "where my pizza is right now",
        outputTokens = 147,
        """
name: Pizza Tracker
colors: #FFF8E1 #FFDAB9 #A1887F #5D4037 #4E3426
label: Pizza Order #PZ-987 | Tracking Now
title: Your Pepperoni Masterpiece
big: 85% | Almost Ready | Cooking
progress: 85% | In Transit | Oven
item: 🍕 | Pepperoni | Extra Cheese | Cooked
item: 🍄 | Mushroom | Garlic Knots | Added
item: 🌶️ | Spicy Red Pepper | Optional | Pending
big: 45 min | Estimated Delivery
button: View Details
link: Change Delivery Time
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a diary page about a rainy day",
        outputTokens = 160,
        """
name: PitterPatter
colors: #4A90E2 #6B4491 #FDEADC #E9C46B #FFFFFF
label: Rainy Day Log, Rain Intensity 5/8
title: Grey Skies & Quiet Thoughts
text: The steady drumming of the rain is the only sound. A perfect invitation to slow down and reflect.
item: 🌧️ | Window condensation | 10:15 AM
item: ☕ | Warm tea brewing | Muted aroma | Now
item: 💭 | Idea about a trip | Unformed in the mist | Pending
item: 🖼️ | Faded watercolor | Blues and greens | Spent an hour
button: Write a thought
link: Check weather forecast
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "seats in a small cinema",
        outputTokens = 159,
        """
name: Cinema Seating
colors: #1A1A2E #4A146A #FFD700 #2A5252 #E0E0E0
label: The Petite Foyer | Bookings Open
title: Premiere Night 74 | Midnight Screening
item: 🎬 | Seat A1 | Plush velvet | 3
item: 🍿 | Seat A2 | Extra large screen view | 4
item: 🛋️ | Seat B5 | Cozy recline | 1
item: 💡 | Seat C2 | Ambient light setting | 2
> big: 74 | Movie Start | 9:00 PM Sharp
button: Reserve Seat Now
link: View Floor Plan
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a voting result for the class trip",
        outputTokens = 220,
        """
name: Spring Adventure Poll
colors: #87CEEB #ADD8E6 #90EE90 #FFD700 #FFA07A
label: Class Trip Voting Results
big: 45 | Votes Cast
bars: 18 21 10 5 6 8 17
title: Trip Destination Votes
bars: 22 15 25 10 5 8 12
item: Mountains | Basecamp Alpha | Majority Choice | 22 of 45
item: Beach | Azure Coast | Strong Contender | 15 of 45
item: City Exploration | Downtown Hub | Steady Support | 10 of 45
item: Forest Hike | Redwood Trail | Quiet Favor | 5 of 45
item: Theme Park | Thrill Zone | Minor Interest | 6 of 45
item: Zoo Visit | Wildlife Park | Less Popular | 8 of 45
button: Submit Votes
link:
""",
    ),
)

internal val components = listOf(
    RealReply(
        ComponentType.CARD,
        "a music player for late night radio",
        outputTokens = 125,
        """
name: Midnight Stream
colors: #3E277E #5A429A #B39DDB #FF6F61 #F3EEDF
art: 📻
title: Late Night Radio
label: Tonight's vibe
text: Tune in for the deep cuts and late-night confessions. Perfect soundtrack for the late shift.
stars: 4
player: 75% | 02:41 | 04:15
tags: Jazz | Blues | Late Night
switch: Shuffle | on
button: Play Now
""",
    ),
    RealReply(
        ComponentType.CARD,
        "something that shows my next flight",
        outputTokens = 108,
        """
name: Horizon Chase
colors: #3B5998 #6A8FB8 #F7F9F9 #B9D5E1 #1A2337
art: ✈️
title: Next Destination
label: Flight 402 | 14:30
stars: 5
text: Boarding window 7B. Connecting in Seattle at 20:45.
tags: Airport | Departure | Pacific
switch: Track ETA | on
""",
    ),
    RealReply(
        ComponentType.BUTTON,
        "a big order button for a taco truck",
        outputTokens = 52,
        """
name: Taco Order Now
colors: #FF6347 #FFD700 #A52A2A #FFFFFF #3CB371
label: Get Your Crunch
button: Order Taco Supreme
link: View Menu
""",
    ),
    RealReply(
        ComponentType.BUTTON,
        "sign up button, neon and loud",
        outputTokens = 42,
        """
name: Ignite
colors: #0A0A1A #1A0A2A #FF00FF #00FFFF #FFFFFF
button: SIGN UP
link: Back to Home
""",
    ),
    RealReply(
        ComponentType.INPUT,
        "where people type their email for a book club",
        outputTokens = 62,
        """
name: Book Club Signup
colors: #3A86FF #1A335A #FFC72C #E6F1FF #FFFFFF
label: Enter your email
input: email@example.com
tags: Book | Club | New

button: Sign Up
""",
    ),
    RealReply(
        ComponentType.INPUT,
        "search field for a recipe app, pastel",
        outputTokens = 56,
        """
name: Recipe Search
colors: #E6F3F1 #FFFFFF #81C784 #4CAF50 #03A9F4
label: Find Your Craving
input: Spaghetti Carbonara
tags: Italian | Comfort | Quick
""",
    ),
    RealReply(
        ComponentType.TOGGLE,
        "dark mode switch for a space game",
        outputTokens = 50,
        """
name: Void Shift
colors: #0A0A1A #1A1A3A #4A7C9A #1A1A3A #FFFFFF
switch: Light Mode | off
label: Adjust viewing spectrum
""",
    ),
    RealReply(
        ComponentType.TOGGLE,
        "turn notifications on and off, minimal",
        outputTokens = 49,
        """
name: Alert Toggle
colors: #3498DB #ECF0F1 #2C3E50 #95A5A6 #FFFFFF
switch: Notifications | on | off
label: Control your alerts
""",
    ),
    RealReply(
        ComponentType.NAVIGATION,
        "bottom bar for a fitness app",
        outputTokens = 48,
        """
name: FitFlow
colors: #2A62FF #FFFFFF #FF4081 #FFEB3B #00BCD4
nav: 💪 Workout | 🥗 Nutrition | 🧘 Recovery | 🏆 Progress
""",
    ),
    RealReply(
        ComponentType.NAVIGATION,
        "tabs for a fashion shop, black and white",
        outputTokens = 51,
        """
name: Atelier
colors: #000000 #FFFFFF #333333 #E0E0E0 #FFFFFF
nav: 🖤 Styles | ✨ New In | 🛍️ Collections | 💡 Lookbook
""",
    ),
    RealReply(
        ComponentType.LIST,
        "my packing list for a weekend at the sea",
        outputTokens = 166,
        """
name: Sea Weekend Prep
colors: #0077BE #FFFFFF #FDEBD0 #333333 #8BC34A
label: Essential Sea Trip Packing List
item: 🎒 | Beach bag | My towel | 1 | 1
item: ☀️ | Sunscreen | SPF 50 | 2 | bottles
item: 💧 | Water bottle | 1L capacity | 1 | filled
cells: Item | Purpose | Quantity | Status
cells: Swimsuit | Water activity | 1 | packed
cells: Swim Trunks | Water activity | 1 | packed
cells: Light Jacket | Evening breeze | 1 | packed
check: 🗺️ | Ocean map | open
check: 🎧 | Waterproof headphones | open
""",
    ),
    RealReply(
        ComponentType.LIST,
        "rows of songs with a small cover each",
        outputTokens = 134,
        """
name: Indie Pop Jams
colors: #FF9966 #44AACC #F0F8FF #3366FF #FFD700
title: Weekend Vibes
item: 🎸 | The Echo Bloom | feeling nostalgic | 123
item: 🎤 | Stellar Drift | late night drive | 456
item: 🎧 | Velvet Hour | chill session | 789
check: Deep cut 1 | done
check: Upbeat anthem 2 | open
check: Slow ballad 3 | open
label: Pop music, relaxed atmosphere, perfect for late evenings
""",
    ),
    RealReply(
        ComponentType.CHART,
        "how much I spent each month, as bars",
        outputTokens = 86,
        """
name: Monthly Spending
colors: #FF6347 #4682B4 #90EE90 #FFD700 #DDA0DD
title: Monthly Expenditure Breakdown
bars: 120 150 90 210 135 80
label: Budget Adherence

big: 210 | Total spent this month
""",
    ),
    RealReply(
        ComponentType.CHART,
        "weekly running distance graph, retro",
        outputTokens = 81,
        """
name: Weekly Runs
colors: #FF6B6B #4E79A7 #F38D9F #FFC300 #3A5B8B
title: Weekly Mileage Progression
bars: 5 6 7 8 7 6 5
label: Weekly running distance
big: 8.5 | Peak performance week

""",
    ),
    RealReply(
        ComponentType.LOADER,
        "a spinner that looks like a planet",
        outputTokens = 42,
        """
name: Celestial Orb
colors: #87CEEB #FFD700 #4B0082 #FFFFFF #36454F
loader: A cosmic planet spins slowly
""",
    ),
    RealReply(
        ComponentType.LOADER,
        "waiting animation while food is cooking",
        outputTokens = 50,
        """
name: Culinary Steam
colors: #D35400 #F39C12 #FFFFFF #A0522D #8B4513
label: Food preparation
loader: Heat rising | Steam forming
""",
    ),
    RealReply(
        ComponentType.DATE_PICKER,
        "pick a day for the camping trip",
        outputTokens = 59,
        """
name: Camp Date Picker
colors: #4CAF50 #E8F5E9 #388E3C #FFEB3B #607D8B
days: July | 14
label: Select your adventure day
button: Confirm Date
""",
    ),
    RealReply(
        ComponentType.DATE_PICKER,
        "calendar to choose my vacation start, warm colors",
        outputTokens = 52,
        """
name: Summer Start
colors: #FF9933 #FFCC66 #FFA07A #FF69B4 #FFE4B5
days: July | 12
label: Your Summer Departure
button: Select
""",
    ),
    RealReply(
        ComponentType.EMPTY_STATE,
        "what to show when there are no saved games yet",
        outputTokens = 64,
        """
name: Game Vault
colors: #007ACC #1E1E1E #E0E0E0 #AAAAAA #FFFFFF
art: 🎮
title: Your collection is empty
text: Start saving your adventures today. Games waiting to be played.
button: Create New Game
""",
    ),
    RealReply(
        ComponentType.EMPTY_STATE,
        "the screen for an empty shopping cart",
        outputTokens = 65,
        """
name: Empty Cart
colors: #FFFFFF #F0F0F0 #4285F4 #1A73E8 #333333
art: 🛒
title: Your cart is waiting
text: Add items to start your shopping experience.
button: Start Shopping
""",
    ),
)

internal val screensOfFeed = listOf(
    RealReply(
        ComponentType.SCREEN,
        "a night at a telescope",
        outputTokens = 47,
        """
name: Stargazer's View
label: Observatory Altitude
title: Deep Field Observation
art: 🔭
big: 3H 45M | Alignment Target
button: Lock View
link: Adjust Focus
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a score of a basketball game",
        outputTokens = 106,
        """
name: Lakers vs. Celtics
big: 110 | Final Score | Lakers
bars: 45 30 62 15 12 18 9
label: Quarter Scores
title: Game Summary
> big: 110 | Final Score | Lakers | 3:45
bars: 45 | 21:32 | 62 | 18:45 | 12 | 9
link: Game stats
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "prices in another country",
        outputTokens = 88,
        """
name: Market Price
label: Tokyo Fruit Stall
title: Seasonal Produce
big: 1250 JPY | Average for a single apple
cells: Apple | Fuji | 1,100 JPY
cells: Strawberry | Dekopon | 950 JPY
cells: Grape | Muscat | 1,350 JPY
button: Add to cart
link: View all fruits
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "high and low tide",
        outputTokens = 85,
        """
name: Tide Tracker
label: Current Location, Sea Level Data
title: Tide Prediction for Port Alpha
big: 4.2m | 14:30 PST
curve: 1.1, 2.5, 4.8, 6.1, 7.9, 5.5, 3.0
button: View Hourly Forecast
link: Set Notifications
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a packing list for Lisbon",
        outputTokens = 220,
        """
> name: Lisbon Adventure
> label: Essential Packing List
> title: Lisbon Checklist
> item: ☀️ | Sunny Day Gear | Layers for varied weather
> item: 🫖 | Essential Food Items | Olive oil, vinho, local cheeses
> item: 👟 | Walking Shoes | Comfortable for hilly cobblestones
> item: 🔌 | Adapters & Chargers | European standard plug set
> item: 🎟️ | Documents & Money | Passport, tickets, €150 cash budget
> input: Need a list of things to pack for a 5-day trip

> name: Lisbon Adventure
> label: Essential Packing List
> title: Lisbon Checklist
> item: ☀️ | Sunny Day Gear | Layers for varied weather
> item: 🫖 | Essential Food Items | Olive oil, vinho, local cheeses
> item: 👟 | Walking Shoes | Comfortable for hilly cobblestones
> item: 🔌 | Adapters & Chargers | European standard plug set
> item: 🎟️ | Documents
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "moving to a new apartment",
        outputTokens = 145,
        """
name: New Home Setup
big: Apartment 4B | Move In Date: 2024-10-15
item: 🔑 | Key Collection | 3 required sets | 1
item: 📦 | Box Inventory | 45 items | 5
item: 🚽 | Plumbing Check | Needs inspection | Pending
item: 💡 | Light Fixtures | 8 new bulbs | 3
item: 🛋️ | Furniture List | Sofa, Bed, Dining Table | 2
bars: 1 2 3 4 3 2 1
label: Remaining critical tasks
button: Start Checklist
link: View Move-Out Info
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a story to fall asleep to",
        outputTokens = 90,
        """
name: Starlight Drift
label: Celestial Calm
title: Deep Space Journey
text: Float away into the velvet quiet of the cosmos. Watch the distant nebulae softly bloom.
item: ✨ | Nebula | Colors | Violet | Indigo
item: 🌌 | Void | Silence | Infinite
item: 🌠 | Comet | Trail | Slow Fade
switch: Slow Down | off
button: Begin Drift

link: Back to Menu
""",
    ),
    RealReply(
        ComponentType.SCREEN,
        "a hedgehog in the garden at night",
        outputTokens = 105,
        """
name: Nocturne Sprout
label: Moonlit garden, midnight
art: 🦔 || title: Hedgehog's vigil
> shape: Round | Small | Soft | 🪴
> glow: 🌙 | Faint | Ethereal
> shadow: 🌑 | Deep | Whispering
> scent: 🌿 | Earthy | Dewdrop
> time: 23:45 | Deep quiet | Full moon
button: Observe the path
link: View nocturnal flora
""",
    ),
)
