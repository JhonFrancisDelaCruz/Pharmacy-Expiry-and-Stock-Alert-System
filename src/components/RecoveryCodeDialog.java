package components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import util.Theme;

/**
 * The pop-up that shows a recovery PIN. The code is only shown here, once, so the window
 * cannot be closed until the person ticks "I have saved it".
 */
public class RecoveryCodeDialog extends AuthDialog {

    /** Blocks until the person has confirmed they saved the code. */
    public static void show(Component parent, String heading, String message, String code) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        new RecoveryCodeDialog(owner, heading, message, code).setVisible(true);
    }

    private RecoveryCodeDialog(Window owner, String heading, String message, String code) {
        super(owner, "PharmaStock - Recovery PIN");
        heading(heading, message);

        JLabel codeLabel = new JLabel(code, SwingConstants.CENTER);
        codeLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        codeLabel.setForeground(Theme.GREEN);
        JPanel codeBox = Theme.card(new BorderLayout());
        codeBox.setBorder(new EmptyBorder(18, 12, 18, 12));
        codeBox.add(codeLabel);
        place(codeBox, 20);

        JButton copy = Theme.secondary(new JButton("Copy code"));
        copy.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(code), null);
                copy.setText("Copied!");
            } catch (IllegalStateException | java.awt.HeadlessException ex) {
                copy.setText("Copy failed - write it down");
            }
        });
        place(copy, 10);

        JCheckBox saved = new JCheckBox("I have saved my recovery PIN");
        saved.setOpaque(false);
        saved.setFocusPainted(false);
        place(saved, 16);

        JButton done = new JButton("Continue");
        done.setEnabled(false);
        done.addActionListener(e -> dispose());
        saved.addItemListener(e -> done.setEnabled(saved.isSelected()));
        actions(done, null);
        done.setPreferredSize(new Dimension(300, 42));
        finish();
    }

    /** The code is shown only once, so the window stays until "Continue" is pressed. */
    @Override
    protected void cancel() {
    }
}
