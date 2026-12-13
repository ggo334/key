package com.dola.qwertykeyboard;

import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * QWERTY soft keyboard (computer-style rows) with:
 *  - lowercase / uppercase shift
 *  - number & symbol page (?123)
 *  - emoji panel with categories
 * Implemented on top of the framework {@link Keyboard} / {@link KeyboardView} so the
 * APK has no external dependencies.
 */
public class KeyboardIME extends InputMethodService implements KeyboardView.OnKeyboardActionListener {

    /** Custom key code for the emoji toggle key. */
    private static final int KEY_EMOJI = -100;
    /** Custom key code for opening the math-symbol page. */
    private static final int KEY_MATH = -101;
    /** Custom key code for returning from math page to the symbol page. */
    private static final int KEY_TO_SYMBOLS = -102;
    /** Hardware modifier keys emulated on the symbol page. */
    private static final int KEY_ESC = -103;
    private static final int KEY_CTRL = -104;
    private static final int KEY_ALT = -105;

    private KeyboardView keyboardView;
    private Keyboard qwertyLower;
    private Keyboard qwertyUpper;
    private Keyboard symbols;
    private Keyboard math;

    private View rootView;
    private View emojiPanel;
    private GridView emojiGrid;
    private LinearLayout categoryRow;
    private ArrayAdapter<String> emojiAdapter;
    private final List<String> emojis = new ArrayList<>();

    private boolean isShift = false;
    /** 0 = QWERTY letters, 1 = digits/symbols, 2 = math symbols. */
    private int page = 0;
    private boolean emojiOpen = false;

    private final List<List<String>> categories = Arrays.asList(
            Arrays.asList(
                    "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🙂",
                    "😉", "😊", "😇", "😍", "😘", "😗", "😙", "😚",
                    "😋", "😛", "😝", "😜", "😏", "😒", "😞", "😔",
                    "😟", "😕", "😠", "😡", "😢", "😣", "😥", "😪",
                    "😫", "😩", "😤", "😖", "😧", "😨", "😬", "😐",
                    "😑", "😶", "😴", "😷", "🤑", "🤓", "😈", "👻",
                    "🤖", "💩"
            ),
            Arrays.asList(
                    "👍", "👎", "👌", "✌️", "✋", "✊", "👋", "👏",
                    "🙌", "👐", "💪", "🙏", "👆", "👇", "👈", "👉",
                    "🖐", "🤝", "💅", "👂", "👃", "👀", "👄", "👅"
            ),
            Arrays.asList(
                    "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼",
                    "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔",
                    "🐧", "🐦", "🐤", "🦆", "🦅", "🦉", "🐺", "🐗",
                    "🐴", "🦄", "🐝", "🐛", "🦋", "🐌", "🐞", "🐢",
                    "🐍", "🐙", "🦀", "🐠", "🐟", "🐳", "🐬", "🦈"
            ),
            Arrays.asList(
                    "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
                    "🤎", "💖", "💗", "💓", "💞", "💕", "💟", "💔",
                    "💌", "🌹", "🥀", "🌻", "🌷", "🌸", "🌺", "🌼",
                    "🍀", "🍁", "🍂", "🌊", "⭐", "🌟", "✨", "🔥",
                    "☀️", "⛅", "🌙", "⚡", "❄️", "☃️", "🎈", "🎉"
            ),
            Arrays.asList(
                    "🍎", "🍕", "🍔", "🍟", "🌭", "🍿", "☕", "🍺",
                    "🧃", "🍰", "🎁", "🎂", "🎵", "🎶", "📱", "💻",
                    "⌚", "📷", "✏️", "📚", "✂️", "⚽", "🏀", "🎧",
                    "🚗", "✈️", "🚀", "⛵", "🏠", "💡", "🔔", "🔒",
                    "🔑", "❓", "❗", "❌", "✅", "➡️", "⬅️", "#️⃣"
            )
    );

    @Override
    public View onCreateInputView() {
        LayoutInflater inflater = getLayoutInflater();
        rootView = inflater.inflate(R.layout.input_view, null);

        keyboardView = rootView.findViewById(R.id.keyboardView);
        keyboardView.setOnKeyboardActionListener(this);
        keyboardView.setPreviewEnabled(false);

        qwertyLower = new Keyboard(this, R.xml.keyboard_qwerty);
        qwertyUpper = new Keyboard(this, R.xml.keyboard_qwerty_upper);
        symbols = new Keyboard(this, R.xml.keyboard_symbols);
        math = new Keyboard(this, R.xml.keyboard_math);
        keyboardView.setKeyboard(qwertyLower);

        emojiPanel = rootView.findViewById(R.id.emojiPanel);
        emojiGrid = rootView.findViewById(R.id.emojiGrid);
        categoryRow = rootView.findViewById(R.id.categoryRow);

        emojiAdapter = new ArrayAdapter<>(this, R.layout.emoji_item, R.id.emojiText, emojis);
        emojiGrid.setAdapter(emojiAdapter);
        emojiGrid.setOnItemClickListener((parent, view, position, id) ->
                commit(emojis.get(position)));

        buildCategoryButtons();
        wireEmojiBottomBar();
        loadCategory(0);
        return rootView;
    }

    private void buildCategoryButtons() {
        String[] icons = {"😀", "👍", "🐶", "❤️", "🎁"};
        for (int i = 0; i < icons.length; i++) {
            TextView tv = new TextView(this);
            tv.setText(icons[i]);
            tv.setTextSize(22);
            tv.setPadding(28, 10, 28, 10);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(6, 4, 6, 4);
            tv.setLayoutParams(lp);
            final int index = i;
            tv.setOnClickListener(v -> loadCategory(index));
            categoryRow.addView(tv);
        }
    }

    private void wireEmojiBottomBar() {
        Button btnAbc = emojiPanel.findViewById(R.id.btnAbc);
        Button btnBackspace = emojiPanel.findViewById(R.id.emojiBackspace);
        Button btnSpace = emojiPanel.findViewById(R.id.emojiSpace);
        Button btnEnter = emojiPanel.findViewById(R.id.emojiEnter);

        btnAbc.setOnClickListener(v -> closeEmojiPanel());
        btnBackspace.setOnClickListener(v -> deleteOne());
        btnSpace.setOnClickListener(v -> commit(" "));
        btnEnter.setOnClickListener(v -> sendEnter());
    }

    private void loadCategory(int index) {
        emojis.clear();
        emojis.addAll(categories.get(index));
        emojiAdapter.notifyDataSetChanged();
    }

    private void toggleEmojiPanel() {
        if (emojiOpen) {
            closeEmojiPanel();
        } else {
            emojiOpen = true;
            emojiPanel.setVisibility(View.VISIBLE);
            keyboardView.setVisibility(View.GONE);
        }
    }

    private void closeEmojiPanel() {
        emojiOpen = false;
        emojiPanel.setVisibility(View.GONE);
        keyboardView.setVisibility(View.VISIBLE);
    }

    private void commit(CharSequence text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
        }
    }

    private void deleteOne() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.deleteSurroundingText(1, 0);
        }
    }

    private void sendHardwareKey(int keyCode) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, keyCode));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, keyCode));
        }
    }

    private void sendEnter() {
        sendHardwareKey(KeyEvent.KEYCODE_ENTER);
    }

    // ---- KeyboardView.OnKeyboardActionListener ----

    @Override
    public void onPress(int primaryCode) {
    }

    @Override
    public void onRelease(int primaryCode) {
    }

    @Override
    public void onKey(int primaryCode, int[] keyCodes) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        switch (primaryCode) {
            case Keyboard.KEYCODE_DELETE:
                ic.deleteSurroundingText(1, 0);
                break;

            case Keyboard.KEYCODE_SHIFT:
                if (page != 0) break;
                isShift = !isShift;
                keyboardView.setKeyboard(isShift ? qwertyUpper : qwertyLower);
                break;

            case Keyboard.KEYCODE_MODE_CHANGE:
                closeEmojiPanel();
                // Toggle between QWERTY letters and the digits/symbols page.
                page = (page == 0) ? 1 : 0;
                keyboardView.setKeyboard(page == 1
                        ? symbols
                        : (isShift ? qwertyUpper : qwertyLower));
                break;

            case KEY_MATH:
                closeEmojiPanel();
                page = 2;
                keyboardView.setKeyboard(math);
                break;

            case KEY_TO_SYMBOLS:
                closeEmojiPanel();
                page = 1;
                keyboardView.setKeyboard(symbols);
                break;

            case KEY_ESC:
                sendHardwareKey(KeyEvent.KEYCODE_ESCAPE);
                break;

            case KEY_CTRL:
                sendHardwareKey(KeyEvent.KEYCODE_CTRL_LEFT);
                break;

            case KEY_ALT:
                sendHardwareKey(KeyEvent.KEYCODE_ALT_LEFT);
                break;

            case KEY_EMOJI:
                toggleEmojiPanel();
                break;

            case KeyEvent.KEYCODE_ENTER:
                sendEnter();
                break;

            case 32:
                ic.commitText(" ", 1);
                break;

            default:
                if (primaryCode >= 0) {
                    char ch = (char) primaryCode;
                    if (page == 0 && isShift) {
                        ch = Character.toUpperCase(ch);
                    }
                    ic.commitText(String.valueOf(ch), 1);
                }
                break;
        }
    }

    @Override
    public void onText(CharSequence text) {
        commit(text);
    }

    @Override
    public void swipeLeft() {
    }

    @Override
    public void swipeRight() {
    }

    @Override
    public void swipeDown() {
    }

    @Override
    public void swipeUp() {
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
