# Recording POWERS gameplay

This separate Fabric 26.4.1 development mod records only the composited Minecraft client image, including the HUD. It does not record audio, the desktop or other windows. Keep private chat, coordinates and identifying details out of public footage.

1. Use a JDK 25 shell. Build against the same game classpath file used by the replay client.

   ```sh
   scripts/video-capture/build.sh "$PWD/build/play/gamecp" "$PWD/build/powers-capture.jar"
   ```

2. Copy the result into the disposable **client** mods directory alongside POWERS. Keep it out of the distributed mod and server. Enable the usual acceptance replay and supply JVM properties for the recording. Use a fresh output name and an FFmpeg executable with the libx264 encoder.

   ```text
   -Dpowers.video.ffmpeg=/absolute/path/to/ffmpeg
   -Dpowers.video.output=/absolute/path/to/playtest.mp4
   -Dpowers.video.startTick=200
   -Dpowers.video.endTick=1400
   ```

3. Use connected ticks from the final expanded replay script. The start tick is inclusive and the end tick is exclusive. Keep the window size fixed, game unpaused and the server connected. Allow the client to render past the end tick. Wait for `POWERS_VIDEO_DONE` in the client log before terminating the client process group.

The MP4 uses 30 fps H.264 with 4:2:0 color. The companion `playtest.mp4.csv` maps zero-based video frames to the connected tick and elapsed nanoseconds when sampled. During render jitter the previous image may be held for up to ten seconds. Use the timeline to find cuts, especially across stalls or menus. The log reports both total and unique captured frames.

For clean combat footage, add `-Dpowers.video.hideChat=true`. Also set `-Dpowers.video.dialogue=true` to show Shadow messages and addressed questions. Leave Minecraft chat visibility at its normal setting so commands, conversations and playback assertions work.
