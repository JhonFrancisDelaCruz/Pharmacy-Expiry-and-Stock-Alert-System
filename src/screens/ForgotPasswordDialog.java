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
 * The "Forgot password?" pop-up opened from the login screen. The person proves who they are
 * with the recovery code they were given at sign-up, then chooses a new password.
 * A recovery code works once, so a new one is shown after a successful reset.
 */
public class ForgotPasswordDialog extends AuthDialog {

    private final JTextField username;
    private final JTextField code;
    private final JPasswordField newPassword;
    private final JPasswordField confirm;
    private String resetUsername;

    /** Shows the window and returns the username whose password was reset, or null if nothing changed. */
    public static String open(Window owner, String usernameSoFar) {
        ForgotPasswordDialog dialog = new ForgotPasswordDialog(owner, usernameSoFar);
        dialog.setVisible(true);
        return dialog.resetUsername;
    }

    private ForgotPasswordDialog(Window owner, String usernameSoFar) {
        super(owner, "PharmaStock - Reset password");
        heading("Reset password",
                "Enter your username and the 6-digit recovery PIN you were given when you created your account.");
        username = textField("Username", "Enter username");
        username.setText(usernameSoFar);
        code = textField("Recovery PIN", "6-digit PIN");
        ((javax.swing.text.AbstractDocument) code.getDocument()).setDocumentFilter(new SixDigits());
        newPassword = passwordField("New password (at least 6 characters)");
        confirm = passwordField("Confirm new password");

        JButton reset = new JButton("Reset password");
        reset.addActionListener(e -> reset());
        JButton back = new JButton("Back to login");
        back.addActionListener(e -> dispose());
        actions(reset, back);
        finish();
    }

    private void reset() {
        try {
            String user = Validator.required(username.getText(), "Username");
            String typedCode = Validator.required(code.getText(), "Recovery PIN");
            if (!typedCode.matches("\\d{6}")) {
                throw new IllegalArgumentException("The recovery PIN must be exactly 6 digits.");
            }
            String pass = Validator.password(new String(newPassword.getPassword()));
            if (!pass.equals(new String(confirm.getPassword()))) {
                throw new IllegalArgumentException("The two passwords do not match.");
            }
            String freshCode = new UserDAO().resetPassword(user, typedCode, pass);
            if (freshCode == null) {
                UiHelper.warn(this, "The username or recovery PIN is not correct.");
                return;
            }
            resetUsername = user;
            RecoveryCodeDialog.show(this, "Password changed",
                    "Your password has been reset. The old recovery PIN no longer works, "
                    + "so keep this new PIN safe. It is shown <b>only once</b>.", freshCode);
            dispose();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** Lets only digits be typed or pasted, up to 6 of them. */
    private static class SixDigits extends javax.swing.text.DocumentFilter {

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                throws javax.swing.text.BadLocationException {
            String digits = text == null ? "" : text.replaceAll("\\D", "");
            int room = 6 - (fb.getDocument().getLength() - length);
            if (room <= 0 && length == 0) {
                return;
            }
            if (digits.length() > room) {
                digits = digits.substring(0, Math.max(room, 0));
            }
            super.replace(fb, offset, length, digits, attrs);
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String text, javax.swing.text.AttributeSet attrs)
                throws javax.swing.text.BadLocationException {
            replace(fb, offset, 0, text, attrs);
        }
    }
}
