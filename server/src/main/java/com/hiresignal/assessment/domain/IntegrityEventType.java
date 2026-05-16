package com.hiresignal.assessment.domain;

/**
 * Types of anti-cheat and integrity violations detected during a session.
 */
public enum IntegrityEventType {
    /** Candidate switched to another browser tab. */
    TAB_SWITCH,
    /** Browser window lost focus. */
    WINDOW_BLUR,
    /** Attempted to copy or paste content. */
    COPY_PASTE_ATTEMPT,
    /** Used prohibited keyboard shortcuts (Alt+Tab, Cmd+Space, etc). */
    KEYBOARD_SHORTCUT,
    /** Exited fullscreen mode. */
    FULLSCREEN_EXIT,
    /** Browser developer tools were opened. */
    DEVTOOLS_OPEN,
    /** More than one face detected in the webcam. */
    MULTIPLE_FACES_DETECTED,
    /** No face detected in the webcam frame. */
    NO_FACE_DETECTED,
    /** Mobile phone detected in candidate's hand. */
    PHONE_DETECTED,
    /** Candidate looking away from the screen for too long. */
    GAZE_AWAY,
    /** Rapid answer changes suggestive of automated scripts. */
    RAPID_ANSWER_CHANGE
}
