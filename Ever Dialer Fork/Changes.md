### Fixes

1. Long-session stability (v41): fixed the app growing heavy after many
   calls, incoming calls appearing late on a locked phone, and the
   proximity sensor stopping until a force-stop. Sensors now run only
   during a call, proximity state resets per call, cleanup is
   deterministic when the last call ends, and the incoming-call screen
   opens directly when the phone is locked.
2. Post-call lag (v52): recording close was running synchronously on the
   main thread and waiting on the capture/encoder threads, which caused
   a 1–2 second freeze after calls. Recording close, missed-call
   duration writes, contact lookup and badge updates now run in the
   background, and call-log re-reads were reduced.
3. Ring-mute bug (v54): the incoming ring-mute button was silencing the
   whole system ring channel without restoring it, so later calls did
   not ring. Muting now applies to the current call only, and any stuck
   mute from earlier versions is cleared on answer, reject, missed
   call, or a new incoming call. This also covers the volume buttons
   while ringing and the notification mute button.
4. The "recording error" notification was removed entirely.
5. Cancelling the call-confirmation dialog now returns to the same
   screen you came from (for example the call log), instead of jumping
   to contacts.
6. Recordings fingerprint lock is asked on entry only, not again when
   leaving the recorder.
7. International numbers now display with the + on the left
   (+966…) in the ongoing/incoming call screen, call log, contacts,
   search, messages, notifications and the floating icon. The isolation
   is display-only; dialling and copying use the clean original number.
8. Message and mute buttons on the incoming-call screen keep readable
   text/icon colors on every theme background.

### Themes and customization

9. Call-log dialpad button position can be moved by dragging from far
   left to far right in settings, with a live preview; the position is
   physical in any language, correctly weighted (50% is exactly the
   center), and its size is adjustable from 60% to 200%, following the
   app display size and adjustable on its own.
   (Settings → Screens & displays → Call log)
10. Ongoing-call notification buttons are selectable and reorderable:
    choose up to three of Notes, Mute, Speaker/Earpiece, Hold and
    Bluetooth, with a live preview. Android allows at most three
    actions per notification on every phone, so End Call was removed
    from the notification options and the three slots serve the other
    actions; ending is done from the full call screen. The
    capsule/Live Updates notification is kept. (Settings → Notifications)
11. Action-button settings redesigned: the original preview stays
    sticky at the top and collapsible sections sit below it (Layout,
    Themes, Size, Appearance). Final layouts are grid and free
    placement; floating-card and arc layouts were tried and then
    removed at my request.
12. Free placement inside every layout, starting from that layout's own
    positions, saved per layout, matching between preview and real
    call, with smooth alignment guide lines and a light haptic while
    dragging.
13. Button shape setting with the app's 52 icon shapes (each shape
    preview shows the answer icon inside it), button rotation 0–360°,
    and optional continuous 360° shape rotation with speed control;
    icons stay upright. All of it reacts in every layout, the preview
    and the real call, including the end-call button, whose text shows
    only above 50% width.
14. 24 dialpad and answer themes: 12 dialpad themes and 12 answer
    themes, shown as live preview cards beside the original styles,
    with the official answer styles renumbered in one named sequence
    starting at 1. Every theme, new and old, has a unified editor:
    swap answer/reject, size, free move with smooth alignment guides,
    HSV colors with alpha and typed HEX, gradient background with
    direction, button shape, transparency, show/hide text, rotation,
    and per-theme reset. Settings are saved per theme and isolated, so
    choosing a theme never changes the default theme's colors.
15. Dialpad themes can color the whole screen or the keypad only, with
    a separate color for the upper part in keypad-only mode.
    Transparency and independent colors cover the call, add-contact
    and delete buttons.
16. Full control of the message and mute buttons in every answer
    style: size, distance from answer/reject, outer/inner/text colors,
    and gradient.
17. 24 colored action-button themes for the ongoing call, beside the
    default, with the same unified editor: size, position, colors,
    gradient, glass effect with strength, shape, transparency, text,
    rotation and reset, saved per theme. Honest limit: the glass is
    tinted transparency with a bright edge, not a real background
    blur, to protect call-screen performance.
18. A custom photo/video background anywhere is never covered by a
    theme color, starts full-size without automatic cropping, and can
    be cropped/positioned manually by drag and zoom. Previews follow
    the chosen app theme until a photo/video is picked.
19. Floating call button: a small circular floating icon by default,
    draggable, tapping it opens the call screen, under its existing
    on/off option. A wide floating call bar (name, timer and the three
    chosen buttons) is available as an optional alternative, useful on
    phones without a capsule. Header position is physical in Arabic.
20. Sliders follow the current app theme color, with a numeric value
    and a reset button.

### Arabic and translation

21. All added strings are completed in all app languages: 497 keys
    were translated into the other languages, and all 26 translation
    maps were verified automatically at 3,536 keys with identical key
    sets, later 3,543 with the multi-call texts. Machine translation
    may still need human review in some languages.
22. Full Arabic audit of remaining English texts, including the
    recorder summary sentence, app/messages/contacts name options, the
    background-customization title, and all multi-call, hold, swap,
    merge and conference texts (for example the held-call bar now
    reads in Arabic instead of "on hold • Tap to swap").
23. First launch opens in the phone language if it is supported,
    otherwise English; a saved language choice is kept.

### Other

24. Backup screen shows the estimated size of each backup section
    beside its option, before choosing it. Nothing else in backup was
    changed. Honest limit: per-theme customizations are not inside the
    backup yet, only the chosen theme is.
25. Fake-call contact choice is now an in-app contact list with
    search, instead of another app's picker.
    
    
    
    
    
Hari, here is the final version with your original package name. The source code and this APK include all my improvements:

- Completed the Arabic localization (recorder, network switch, app texts, and all remaining English in settings, dialogs and menus)
- Arabic letters under the dialpad numbers are now separated instead of joined
- Fixed the reversed swipe direction in Arabic: the row follows the finger, and swiping right/left executes the configured right/left action
- Ongoing call now requests Android 16 Live Update promotion so it shows in Honor's Magic Capsule
- New option: tapping the floating bubble opens the ongoing call directly in full screen
- Removed the large empty space above the call screen and made it open instantly
- Fixed the in-call dialpad appearing reversed in Arabic
- Moved the backspace key next to the call button, matching the other keys' size and style
- Long-press call now discovers all installed WhatsApp clients, including modified ones like Plus and Pro
- Three new answer styles: iOS slider, direct buttons, and diagonal swipe
- Six new app icons
- Performance fixes: shape rotation loop runs only when enabled, voicemail sync only when configured, SMS cache capped, and the release build is minified to 16MB like the official one
- Fixed the false recording error notification when a successful recording already exists

The APK is signed with my test key, so you can re-sign it with your key and install it. The CHANGES.md file inside the source has the full details. Thank you again for the credit.

