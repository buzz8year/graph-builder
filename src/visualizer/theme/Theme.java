package visualizer.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import visualizer.font.SystemFontFamily;
import javax.swing.border.EmptyBorder;
import javax.swing.*;
import java.awt.*;

// The theme body below is the look-and-feel configuration, moved verbatim out of
// ApplicationRunner. It reads the palette/typography constants via static import so
// the UIManager keys keep their original bare names (BG, UI_FONT, ...).
import static visualizer.theme.Palette.*;
import static visualizer.theme.Typography.*;

/**
 * NOTE: Look-and-feel / theme configuration for the app: installs FlatDarkLaf and applies
 * every UIManager style key. ApplicationRunner.main() calls apply() before building
 * any window. This is the single place that decides the app's visual theme.
 */
public final class Theme
{
    private Theme() {}

    public static void apply()
    {
        String fam = SystemFontFamily.get();

        // NOTE: single canonical font (plain, UI_SIZE)
        Font base = UI_FONT;

        try
        {
            FlatDarkLaf.setup();

            // NOTE: Accent + focus ring (indigo, thin border, like the reference inputs).
            UIManager.put("Component.accentColor", ACCENT);
            UIManager.put("Component.focusColor", ACCENT);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("Component.borderWidth", 1);
            UIManager.put("Component.borderColor", BORDER);
            UIManager.put("Component.borderColorFocused", BORDER);
            UIManager.put("Button.default.startBackground", ACCENT);
            UIManager.put("Button.default.startForeground", TEXT);

            // NOTE: Zoning copied from the chat window: grey pane, darker cards,
            // raised controls on hover, thin separators.
            UIManager.put("Panel.background", BG);
            UIManager.put("content.background", BG);
            UIManager.put("OptionPane.background", BG);
            UIManager.put("OptionPane.messageForeground", TEXT);
            UIManager.put("Tree.background", BG);
            UIManager.put("control", PANEL);
            UIManager.put("Button.background", SURFACE);
            UIManager.put("Button.foreground", TEXT);
            UIManager.put("Button.default.background", ACCENT);
            UIManager.put("Button.default.foreground", new Color(0xffffff));

            // NOTE: Zoning: near-black chrome, subtle card surfaces, thin separators.
            UIManager.put("MenuBar.background", RAIL);
            UIManager.put("JMenuBar.border", new EmptyBorder(0,0,0,0));
            UIManager.put("Menu.foreground", TEXT);
            UIManager.put("Menu.background", RAIL);
            UIManager.put("Menu.foreground", TEXT);
            UIManager.put("Menu.selectionBackground", SURFACE);
            UIManager.put("MenuItem.background", PANEL);
            UIManager.put("Menu.iconTextGap", 20);
            UIManager.put("MenuItem.selectionBackground", SURFACE);
            UIManager.put("MenuItem.selectionForeground", TEXT);
            UIManager.put("PopupMenu.background", PANEL);
            UIManager.put("PopupMenu.borderColors", BORDER);
            UIManager.put("TextField.background", SURFACE);
            UIManager.put("TextField.foreground", TEXT);
            UIManager.put("Label.foreground", TEXT);
            UIManager.put("Separator.foreground", BORDER);

            // NOTE: Corner radii from the chat's geometry tokens: controls/rows 6px,
            // fields 8px, cards 10px, composer 18px.

            // NOTE: control-radius
            UIManager.put("Component.arc", 6);
            UIManager.put("Button.arc", 6);

            // NOTE: row-radius
            UIManager.put("MenuBar.arc", 6);
            UIManager.put("Menu.arc", 6);
            UIManager.put("MenuItem.arc", 6);

            // NOTE: card-radius
            UIManager.put("PopupMenu.arc", 10);
            // NOTE: composer-radius
            UIManager.put("TextComponent.arc", 18);

            // NOTE: Tight padding on controls (chat button padding 6/10), roomier fields.
            UIManager.put("Button.margin", new Insets(6, 10, 6, 10));
            UIManager.put("TextField.margin", new Insets(8, 12, 8, 12));

            // NOTE: Demo selector: transparent fill, roomy padding, rounded thin border.
            UIManager.put("ComboBox.background", new Color(0, 0, 0, 0));
            UIManager.put("ComboBox.buttonBackground", new Color(0, 0, 0, 0));
            UIManager.put("ComboBox.padding", new Insets(10, 10, 10, 10));
            UIManager.put("ComboBox.margin", new Insets(0, 0, 0, 0));
            UIManager.put("ComboBox.borderColor", new Color(0, 0, 0, 0));
            UIManager.put("ComboBox.arc", 40);

            // NOTE: SF-style typography across the UI: set EVERY component font key
            // (and the FlatLaf bold-font companions) to the resolved SF family,
            // so all text in the app renders in the same typeface.
            applySystemFont(fam);
        }
        catch (Throwable t)
        {
            System.err.println("FlatLaf unavailable, using default L&F: " + t.getMessage());
        }
    }

    public static void applySystemFont(String fam)
    {
        String[] keys = {
            "control.font", "Label.font", "Button.font", "Menu.font", "MenuBar.font",
            "MenuItem.font", "MenuItem.acceleratorFont", "PopupMenu.font",
            "TextField.font", "TextArea.font", "EditorPane.font", "FormattedTextField.font",
            "PasswordField.font", "OptionPane.messageFont", "OptionPane.buttonFont",
            "ToolTip.font", "List.font", "Table.font", "TableHeader.font",
            "Tree.font", "ComboBox.font", "Slider.font", "ProgressBar.font",
            "SplitPane.font", "TabbedPane.font", "Viewport.font", "Panel.font",
            "Frame.font", "Dialog.font", "FileChooser.font", "Separator.font",
            "TitlePane.font", "ToggleButton.font", "Spinner.font",
            "CheckBox.font", "RadioButton.font", "LinkLabel.font",
            // NOTE: FlatLaf bold companion keys -> forced to PLAIN so no text is bold.
            "swingBoldFontAdd", "swingBoldFontControl", "swingBoldFontH1",
            "swingBoldFontH2", "swingBoldFontH3", "swingBoldFontMenu",
            "swingBoldFontParagraph", "swingBoldFontSectionHeader", "swingBoldFontSmall",
            "swingBoldFontTitle", "swingBoldFontWarningMessage", "swingBoldFontErrorMessage",
            "flatlaf.font", "flatlaf.boldFont",
        };
        for (String k : keys)
            UIManager.put(k, UI_FONT);   // NOTE: one font for everything: same family/size/plain

        // NOTE: FlatLaf syntheses bold by adding a point-size delta; disable it.
        UIManager.put("swingBoldFontAdd", 0);

        // NOTE: Family-name string keys.
        UIManager.put("Label.fontFamily",   fam);
        UIManager.put("control.fontFamily", fam);
    }
}
