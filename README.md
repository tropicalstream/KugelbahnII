# Kugelbahn II

Created by **gomie**. [tropicalstream](https://github.com/tropicalstream) is a contributor.

[Download the APK and watch the trailer](https://github.com/tropicalstream/KugelbahnII/releases/tag/v2.6).

Kugelbahn II is a stereoscopic marble-run game for RayNeo X3 Pro. To install the release APK, connect the glasses with USB debugging enabled and run `adb install -r KugelbahnII-debug.apk`. Then open **Kugelbahn II** on the glasses.

Version 2.6 brings ten mechanical sculptures and eight selectable camera views to RayNeo X3 Pro. A 12-second animated title sequence opens the show. Tap once to skip it or double tap to go straight to settings. In **Replay intro**, the current machine waits while the title sequence plays.

## Controls

| Gesture | During the run | In settings |
| --- | --- | --- |
| Swipe horizontally on the right arm | Previous or next view | Move one row |
| Tap the right arm | Pause or resume | Choose the highlighted row or cycle its value |
| Double tap the right arm | Open settings | Close and return to the run |
| Turn or tilt your head | Change the viewing angle | Head motion can be disabled |
| Tap the left arm | Recenter | Recenter |

Double tap, tap **New track**, swipe to a machine, then tap to load it. Every track is available from the start. Use **Exit** to leave the app. **Each track starts with one marble at the top of the lift**, including a reload of the current track and the first launch after an upgrade. Use **Marbles** to set a total of two, four or eight during a run. The selected machine, view, speed, depth, effects, sound, music and head motion survive a restart.

The lead marble has a polished silver finish with reflected panels and a local approximation of the rails. The second marble is red. Four adds gold and cyan. Eight adds blue, green, violet and pink. Existing marbles keep their colors when the count changes.

## Choose a view

Double tap, swipe to **View** and tap. Swipe through the eight choices and tap to apply one. During a run you can also swipe directly between views. From Showcase, swipe forward once for Ball POV.

| View | What you see |
| --- | --- |
| Showcase | The whole sculpture in a slow, rocking orbit |
| Ball POV | The path ahead from the center of the silver marble |
| Marble cam | The same marble from an external moving camera |
| Trackside | A fixed close view along the front rail |
| Bird’s eye | Rail crossings from above |
| Orbit | A complete circuit around the machine |
| Lift study | The mechanism that returns each ball to the top |
| Director | Camera moves timed to the seven stops of Light Years and the eight eras of Pixel Odyssey. Other tracks change views every eight seconds. |

Ball POV uses 42% of your selected speed. It keeps the ball’s spin separate from your viewing direction, follows the rail through inversions and looks across the machinery on the climb. Use Slow for a gentler ride. The camera has a smaller stereo separation in this view. **Depth → Flat** provides identical eye views.

## Machines

| Track | Watch for |
| --- | --- |
| The Orrery | A seven-coil Gauss cannon accelerates the marble into the planetary loop. After the vortex, the marble hops across seven xylophone keys. |
| Brass Cascade | A pin bank advances the dial. A tipping bucket catches and releases the marble onto a see-saw before the ten return bars. |
| Light Years | Follow a light echo to the Moon, circle Saturn, visit the Crab Pulsar and swing around the Milky Way’s central black hole on the way to Andromeda. |
| Spring Tide | Spring drums launch the marbles through three brass targets. A Gauss cannon restores energy before the vertical loop. |
| Night Bloom | The upper bridge sets off a five-bob Newton’s cradle. Interleaved figure eights cross at different heights around two articulated flowers. Bells and pinwheels respond to the passing balls. |
| Steamworks | A chain lift feeds the overhead brass hoops. The train circles a riveted boiler with a pressure gauge and exhaust, then strikes six xylophone bars above the wood base. A crank and connecting rod drive the piston. |
| The Viaduct | A chain elevator feeds two smooth chrome rails through a red and yellow steel truss bridge. A travelling hoist carries a swinging hook below the bridge. Follow the helix around the signal rotor, through the lower bends and across eight bars. |
| Pinfall | A feed ramp drops one marble onto an inclined cabinet. Sixty pegs in seven staggered rows interrupt its path. Look for the illuminated collars at each strike and the five bars on the return. |
| Grand Tour | Follow all 14 mechanisms from the TapKugelbahn catalogue in one circuit. The current mechanism appears at the top left. The lift returns the marble to the see-saw. |
| Pixel Odyssey | Play through eight eras of video games, from an oscilloscope rally to a rotating portal. Collect four diamonds, race a car around the spiral and light the elevator on the way home. |

**The Viaduct** has 73.7481 simulation units of rail along the ball’s path between the top and bottom of the lift, twice the 36.8740 units in Steamworks. The rectangular base has twice the nominal surface area of the Steamworks ellipse. The ball and rail gauge stay at the original scale.

### Light Years

Double tap, tap **New track**, select **03   Light Years**, then choose **Director** under **View**. The camera follows the light sources along a 171-unit track. From Director, swipe forward once for Showcase and twice for Ball POV. The forward camera looks into the bends as you pass the rings of Saturn.

The readout gives the approximate time light takes to reach Earth from each source. The colored marks count the seven stops. Each camera cut follows the marble’s progress, so changing the speed keeps the labels aligned. Times in the first column use Normal speed in Director. The silver marble completes a lap in 48.85 seconds.

| Lap time | Stop | Time for light to reach Earth | What to watch |
| --- | --- | --- | --- |
| 0.00 s | [The Moon](https://science.nasa.gov/mission/webb/science-overview/science-explainers/how-does-webb-see-back-in-time/) | 1.3 seconds | The green pulse leaves Earth, reflects at the Moon and returns. Listen for three pings, 1.3 seconds apart. |
| 5.35 s | [The Sun](https://spaceplace.nasa.gov/all-about-the-sun/en/) | 8 min 20 sec | Arches of plasma stretch above a moving surface. |
| 10.73 s | [Saturn](https://science.nasa.gov/solar-system/resources/faq/what-time-is-it-in-space/) | Roughly 74–84 minutes | Watch the planet’s shadow cross the rings. Earth and Saturn move, so the travel time varies. |
| 17.32 s | [Proxima Centauri](https://science.nasa.gov/sun/facts/) | 4.24 years | Look for the little rocky world circling this red dwarf. |
| 21.74 s | [Crab Pulsar](https://science.nasa.gov/3d-resources/crab-nebula/) | 6,500 years | The opposing jets turn slowly on screen. The quick buzz uses the pulsar’s approximate 30 pulses per second. |
| 28.27 s | [Sagittarius A*](https://science.nasa.gov/image-article/apod-2013-september-6-the-quiet-sagittarius-a/) | 26,000 years | Glowing gas curves around the shadow of the black hole at the heart of the Milky Way. |
| 36.36 s | [Andromeda](https://science.nasa.gov/missions/hubble/hubble-zooms-into-the-rosy-tendrils-of-andromeda/) | 2.5 million years | The marble sweeps past the spiral arms. The light we see from this galaxy today left long before our species appeared. |
| 42.74 s | Homeward | — | The return lift carries the marble past ten luminous rings and back to Earth. |

The route compresses distances, object sizes and orbital speeds for the glasses. The black hole is a stylized illustration of gravitational lensing. The sounds are an original score and interpretations of the motion and signals. The green light’s 2.6-second round trip is timed in simulation seconds. Ball POV runs the entire simulation at 42% of the selected speed.

Earth uses NASA Earth Observatory’s [Blue Marble Next Generation](https://science.nasa.gov/earth/earth-observatory/blue-marble-next-generation/base-topography-bathymetry/). The Moon uses the Lunar Reconnaissance Orbiter color map from Ernie Wright’s [CGI Moon Kit](https://science.nasa.gov/svs/cgi-moon-kit/) for NASA’s Scientific Visualization Studio. The atmosphere, clouds, stellar surfaces, particle jets, spiral arms and sky are generated by the renderer.

The score combines celesta, synthesizer, strings and horns. Sound supplied the instrumental and the source recording for two effects. The game sends each sound toward the apparent position of its source, including each end of the lunar echo. Run `python3 tools/cosmos/mix.py` with NumPy and SoundFile to prepare the PCM files and `python3 tools/cosmos/noise.py` with NumPy to recreate the texture fields. The project includes both the generated data and its inputs.

### Pixel Odyssey

Double tap, select **New track**, then select **10   Pixel Odyssey**. Choose **Director** to follow the history of games from one camera setup to the next. From Director, swipe forward once for Showcase and twice for Ball POV. The colored strip under each caption shows the lead marble’s progress.

The score counts every active marble. One silver marble earns 6,050 points per lap. The total carries over to the next lap and resets when loading a machine. Adding marbles keeps the points already earned. The following times are measured from release at Normal speed, outside Ball POV.

| Time | Era | What the marble sets in motion |
| --- | --- | --- |
| 0.0 s | 1958 · Oscilloscope tennis | A green phosphor trace follows the flight over the net. Two electronic pips mark takeoff and landing. |
| 1.3 s | 1970s · Paddle arcades | Four moving bats return the ball across a white dashed line. Each side has a different pitch. |
| 3.9 s | 1980s · Pixel shooters | Each pad fires a beam at a hovering pixel moth. The target breaks apart and reassembles. |
| 7.4 s | 8 / 16-bit · Platform games | The spring pads throw the marble across four gaps. Each spinning diamond rises and sounds as the marble passes. |
| 12.3 s | 1990s · Polygon racing | A pace car and three engine surges lead into the spiral beneath a striped sunset. |
| 18.7 s | 2000s · Online worlds | Three packets travel from the rail toward the turning globe. |
| 20.1 s | 2010s · Voxel builders | Four thuds raise a little block skyline from the deck. |
| 22.0 s | 2020s · Immersive games | Seven rings pulse in sequence and the pink heart awards 1,000 points. |
| 25.2 s | 1UP | Eight chevrons respond to the chain lift. The next lap begins at 33.55 seconds. |

The opening takes its cue from the 1958 demonstration described by [Brookhaven National Laboratory](https://www.bnl.gov/about/history/firstvideo.php). Later scenes draw on [The Strong’s Video Game History Timeline](https://www.museumofplay.org/video-game-history-timeline/) and the [Computer History Museum’s Graphics & Games timeline](https://www.computerhistory.org/timeline/graphics-games/). The decades are themes for the ride. Several technologies span more than one era. The models, characters, artwork and cues were created for this track.

**Pixel Odyssey** has its own original stereo score. A pulse synth gives way to FM bells and a breakbeat. Sound generated the instrumental and the source recording for the laser, race engine and portal. The mixer positions these effects and the synthesized event sounds in camera space. Music crossfades when entering and leaving this track. The title mix stays the same. Run `python3 tools/arcade/mix.py` with NumPy and SoundFile to recreate the track’s audio resources.

### Grand Tour

Select track 09 in **New track**. Swipe once from Showcase for **Ball POV** or twice for **Marble cam**. The first-person view stays upright on the Ferris wheel and follows the marble through the full inversion in the loop.

The path from release to pickup measures 139.1 simulation units. At Normal speed in Showcase, one lap takes about 50 seconds including the return lift. The timings below start at release. Times in Ball POV are longer because that view runs in slow motion.

| Seconds | Mechanism | What to look for |
| ---: | --- | --- |
| 0.3 | See-saw | The plank tips when the marble passes its pivot. |
| 1.7 | Tipping bucket | The counterweight swings as the scoop catches and pours. |
| 3.6 | Newton’s cradle | The far bob swings away and returns with a second, spatially separated knock. |
| 5.6 | Trommel | The slatted drum carries the marble up its inner wall and lets it fall back. |
| 8.3 | Gravity funnel | Two and a half tightening orbits lead into the drain. |
| 16.2 | Snake | A series of reverse bends crosses the middle deck. |
| 18.3 | Archimedes screw | A rotating helical flight pushes the marble up an incline. |
| 22.2 | Ferris wheel | Four upright gondolas swing around the axle. The rider descends through half a turn. |
| 26.2 | Pachinko | Five alternating studs deflect the marble down the slope. |
| 28.7 | Gauss cannon | Seven coils surround the launch that drives the loop. |
| 29.2 | Vertical loop | The marble passes a bell upside down at the summit. |
| 30.5 | Xylophone | Six ballistic hops land on six separate keys. |
| 33.2 | Double spiral | The marble rides the outer rails beside a second, illuminated strand half a revolution away. |
| 40.3 | Corkscrew | The final turn unwinds beneath the crossing. |
| 43.7 | Chain elevator | A carrier collects the marble and returns it to the top. |

### Mechanical influences

The zigzag and clock hand in Brass Cascade grew out of the rolling-ball clock escapement. The illustrated [National Museums Scotland account](https://www.nms.ac.uk/discover-catalogue/congreve-rolling-ball-clock-zigzagging-through-time) and the [Science Museum Group instrument record](https://collection.sciencemuseumgroup.org.uk/objects/co8558099/rolling-ball-clock-by-e-dent-and-co) describe the original pivoting table. Our clock uses a fixed descending path and a pin trigger.

[George Rhoads’s ball machines](https://georgerhoads.com/faqs/) inspired the close connection between a moving mechanism and its audible response. All layouts and meshes here were built for this project.

## Sound and image

**Title Run** plays the first 12 seconds of the default TapKugelbahn title simulation with stereo motion and alternating echoes. The local app plays the opening live through SoundPool. It starts with a roll, a knock at 1.91 seconds, six xylophone strikes from 3.175 to 4.267 seconds and mechanical sounds at the end. The central sphere and six title bars respond to the original strike times. Music controls the opening and main score.

The source is the compiled level-one title engine in the local TapKugelbahn project and its WAV recordings. The linked video is a demo in that project's README. Its audio was not used or compared. The earlier **Six Steps** arrangement is archived separately from the active soundtrack.

The xylophone sample comes from [Xylophone jingle.wav](https://commons.wikimedia.org/wiki/File:Xylophone_jingle.wav) by spazzo_1493 under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/). The stereo edit resamples and pans the recording, with delayed reflections. Additional credits and source links are included in the APK and in `tools/intro/SOUND_CREDITS.md`. Run `python3 tools/title_mix.py` with NumPy and SoundFile to regenerate the opening from the included event trace. The capture code in `tools/title` runs the original game's compiled Game class with level one selected. `tools/remix.py` recreates the two Steamworks samples and the older mix.

The original 96-second score **Meridian** uses mallets, plucked strings, piano and sustained strings. Sound generated the instrumental and a separate dry mechanical effects take. Short ramps protect the score seam. The effects were cut into seven individual sounds, normalized and repitched in the mixer. Rolling surface noise follows ball speed. The stereo balance follows each source in camera space, with short cross-channel reflections and a slight dip in the music when a mechanism strikes. Sound and music have independent controls. No network or recorded microphone input is needed.

The renderer draws a separate 640 × 480 perspective for each eye on a 1280 × 480 surface. It uses a capped stereo shift, full 3D geometry, four-sample antialiasing, a directional shadow map, animated rigid parts, reflected light from moving marbles, sparks and a bloom pass. The menu is drawn at zero disparity.

### How the simulation works

Course.kt integrates motion along sampled rails with gravity, the 5/7 factor for a rolling solid sphere, speed-dependent loss, powered launches and pin losses. Spring jumps follow ballistic arcs. Slot timing keeps the lift baskets aligned with the marbles. Rendering and sound share this simulation clock. On Pinfall the rails stop at the board. A fixed 240 Hz solver applies gravity along the plane, resolves sphere-to-pin penetration and reflects the normal component of velocity with 0.77 restitution. The result is cached so the same launch always produces the same 12 impacts. Each impact triggers a localized sound and a ring around the pin. In Grand Tour the rails guide the marble between mechanisms. Timed transfers use a shared path for the carrier and marble. The cradle and magnetic launch use timed responses, and the five-stud section follows a defined route. The secondary strand of the double spiral is decorative, as in TapKugelbahn.

## Build and run

Use JDK 17 and Android SDK 35. This project includes the Gradle 8.9 wrapper. Download Mercury Android SDK v0.2.2 from the [RayNeo ARDK download page](https://rayneo.gitbook.io/rayneo-devdoc/x-xi-lie/android-kai-fa/ardk-xia-zai) and place `MercuryAndroidSDK-v0.2.2-20250717110238_48b655b3.aar` in `app/libs/`. Use your Android SDK environment or set `sdk.dir` in `local.properties`. The Android package is `com.rayneo.kugelbahn2`.

```sh
./gradlew --offline assembleDebug testDebugUnitTest lintDebug
adb install -r app/build/outputs/apk/debug/KugelbahnII-debug.apk
adb shell am start -n com.rayneo.kugelbahn2/.MainActivity
```

On a fresh workstation omit --offline for the first build to populate the dependency cache. The APK is signed with the local Android debug key. Use a private release keystore for distribution.

The debug build also contains Studio, a shell-only preview activity. With one X3 Pro connected, run `tools/reel.sh Light-Years.mp4 light` for a 51-second preview of track 03 with the Director camera. Run `tools/reel.sh Pixel-Odyssey.mp4 arcade` for a 36-second look at track 10 using the same camera path as Director. Run `tools/reel.sh Grand-Tour.mp4 tour` for a 52-second full circuit including a two-second opening shot. Run `tools/reel.sh Viaduct-Pinfall.mp4 expansion` for tracks 07 and 08. Run `tools/reel.sh Steamworks.mp4 true` from the project root for the title, Steamworks, Ball POV and Trackside. Run `tools/reel.sh` for the first five machines. It reads the app's own left viewport with stereo offset disabled and mixes audio from the same simulation at 48 kHz. It uses no other screen or audio sources. FFmpeg on the Mac assembles the preview. The other three reels run for 33.6 seconds each. The camera moves are scripted for the reel. See `adb logcat -s Kugel` for frame rate and command reports.

### Source guide

* LightYears.kt and Planetarium.kt set the flight path, light-travel times, relay gates, tracked cameras, models and lift. CosmosTest.kt checks the timing, surface clearance and camera cues. The astronomy shaders live in app/src/main/assets/gl.
* Odyssey.kt and Arcade.kt define the video game timeline, camera cuts, scenery and reactive parts. OdysseyTest.kt checks score, captions and pickups.
* Course.kt, TrackParts.kt, Pegboard.kt, Ride.kt and Space.kt contain the routes, lift timing, gravity and camera math.
* Sculpture.kt, Workshop.kt, Construction.kt and Geometry.kt construct the meshes and animate their parts.
* Gallery.kt, Input.kt and Hud.kt handle the cameras, sensor input, gestures and menus.
* Painter.kt and app/src/main/assets/gl implement the OpenGL ES 3 rendering passes.
* StageSound.kt and app/src/main/res/raw contain the mixer and little-endian 48 kHz PCM16 samples. Meridian, Light Years, Pixel Odyssey and Title Run are stereo and the effects are mono until positioned live.
* SimulationTest.kt checks the silver lead and extra marble colors, all 14 steps, carrier positions, track and marble clearances, acceleration through the jumps, loop contact speed, geometry bounds, menu and view changes, pause behavior, intro controls, first-person horizon continuity and event timing at two frame rates.
