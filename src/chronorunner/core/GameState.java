package chronorunner.core;

/** All top level screens the game can be in. Used as the State Pattern key. */
public enum GameState {
    MAIN_MENU,
    HOW_TO_PLAY,
    LEVEL_SELECT,
    STORY,
    CHARACTER_SELECT,
    PLAYING,
    PAUSED,
    VICTORY,
    GAME_OVER,
    TRUE_ENDING
}
