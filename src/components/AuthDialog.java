package components;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import util.Theme;

/**
 * A pop-up window in the same style as the login card: a heading, labelled fields,
 * one main button and a small link underneath. Used by sign-up, forgot password and the recovery code.
 */
public abstract class AuthDialog extends JDialog {

    private final JPanel card = Theme.card(new GridBagLayout());
    private JButton mainButton;
    private int row;

    protected AuthDialog(Window owner, String windowTitle) {
        super(owner, windowTitle, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setResizable(false);
        card.setBorder(new EmptyBorder(28, 32, 28, 32));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancel();
            }
        });
        getRootPane().registerKeyboardAction(e -> cancel(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Called by the X button and Esc. Override to stop the window from being closed. */
    protected void cancel() {
        dispose();
    }

    protected void heading(String title, String subtitle) {
        JLabel big = new JLabel(title);
        big.setFont(Theme.font(Font.BOLD, 22));
        JLabel small = new JLabel("<html><body style='width:290px'>" + subtitle + "</body></html>");
        small.setForeground(Theme.MUTED);
        place(big, 0);
        place(small, 6);
    }

    protected JTextField textField(String label, String hint) {
        JTextField field = new JTextField();
        Theme.field(field, hint);
        field.setPreferredSize(new Dimension(300, 40));
        place(new JLabel(label), 16);
        place(field, 6);
        return field;
    }

    protected JPasswordField passwordField(String label) {
        JPasswordField field = new JPasswordField();
        Theme.field(field, null);
        field.setPreferredSize(new Dimension(300, 40));
        place(new JLabel(label), 16);
        place(field, 6);
        return field;
    }

    /** The main green button, with an optional text link under it. */
    protected void actions(JButton main, JButton link) {
        mainButton = Theme.primary(main);
        main.setPreferredSize(new Dimension(300, 42));
        place(main, 24);
        if (link != null) {
            JPanel centered = Theme.clear(new FlowLayout(FlowLayout.CENTER, 0, 0));
            centered.add(Theme.link(link));
            place(centered, 14);
        }
    }

    /** Adds one row to the card. */
    protected void place(JComponent part, int spaceAbove) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(spaceAbove, 0, 0, 0);
        card.add(part, c);
    }

    /** Call last, once everything has been added. */
    protected void finish() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(Theme.PAGE);
        page.setBorder(new EmptyBorder(24, 24, 24, 24));
        page.add(card);
        setContentPane(page);
        if (mainButton != null) {
            getRootPane().setDefaultButton(mainButton);
        }
        pack();
        setLocationRelativeTo(getOwner());
    }
}
