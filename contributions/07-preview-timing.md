# Use the dwell interval to prepare native video previews

The current TrailerController waits the whole selected delay (1, 2.5, or 5
seconds) before creating/starting the player. YouTube then loads its embed,
starts playback, and waits an additional 1 second after PLAYING before reporting
onFirstFrame. The UI fades the preview in afterward. Increasing the dwell
setting currently delays the same startup sequence; it does not mask it.

Proposed native-player change: treat dwell as the earliest reveal time. Prepare
the selected Steam/local video during a short settled-focus period, keep it
silent and covered until both dwell and first-frame readiness are satisfied,
then reveal and apply the user's sound choice. Cancel on focus change,
backgrounding, idle/suppression, or Never/reduced-motion settings. Prepare only
one selected candidate and reuse the existing player. Do not load every video
on boot or play audio behind the poster.

This needs explicit preparing/ready state and cancellation tests; it is not
implemented in fork.4.

YouTube limitation: its documented embedded-player rules require visible
autoplay and prohibit overlays that obscure the player. Playing invisibly for
the dwell interval to age out its UI is therefore unsuitable for an upstream
implementation using the official embed. Preparing an embed without playback
also does not guarantee that its startup UI will have disappeared at reveal.
The earlier suggestion to extend the poster hold over playing YouTube video
did not account for those documented requirements and should not be treated as
the planned YouTube fix.

Reference: [YouTube embedded-player requirements](https://developers.google.com/youtube/terms/required-minimum-functionality).
