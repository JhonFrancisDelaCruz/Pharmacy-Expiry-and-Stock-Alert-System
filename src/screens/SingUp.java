package screens;

import components.AuthDialog;
import components.RecoveryCodeDialog;
import dao.UserDAO;
import java.awt.Window;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import util.UiHelper;
import util.Validator;

/**
 * The "Create account" pop-up opened from the login screen.
 * After the account is saved, a window shows its one-time recovery PIN.
 */
public class SingUp extends AuthDialog {

    private final JTextField fullName;
    private final JTextField username;
    private final JPasswordField password;
    private final JPasswordField confirm;
    private String createdUsername;

    /** Shows the window and returns the new username, or null if the person went back without signing up. */
    public static String open(Window owner) {
        SingUp dialog = new SingUp(owner);
        dialog.setVisible(true);
        return dialog.createdUsername;
    }

    private SingUp(Window owner) {
        super(owner, "PharmaStock - Create account");
        heading("Create account",
                "Set up your PharmaStock login. You will get a recovery PIN to use if you forget your password.");
        fullName = textField("Full name", "Enter your full name");
        username = textField("Username", "Choose a username");
        password = passwordField("Password (at least 6 characters)");
        confirm = passwordField("Confirm password");

        JButton create = new JButton("Create account");
        create.addActionListener(e -> create());
        JButton back = new JButton("Back to login");
        back.addActionListener(e -> dispose());
        actions(create, back);
        finish();
    }

    private void create() {
        try {
            String name = Validator.fullName(fullName.getText());
            String user = Validator.username(username.getText());
            String pass = Validator.password(new String(password.getPassword()));
            if (!pass.equals(new String(confirm.getPassword()))) {
                throw new IllegalArgumentException("The two passwords do not match.");
            }
            String code = new UserDAO().register(user, name, pass);
            if (code == null) {
                UiHelper.warn(this, "The username \"" + user + "\" is already taken. Choose another one.");
                return;
            }
            createdUsername = user;
            RecoveryCodeDialog.show(this, "Account created",
                    "Welcome, " + escape(name) + "! Keep this recovery PIN safe. "
                    + "It is the only way to reset your password if you forget it, "
                    + "and it is shown <b>only once</b>.", code);
            dispose();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** The name is typed by the person and goes into an HTML label, so it must not be read as HTML. */
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
