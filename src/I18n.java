import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class I18n {
    private static final Logger log = LogManager.getLogger(I18n.class);

    private static Locale locale = new Locale("uk");
    private static ResourceBundle bundle;

    static {
        reloadBundle();
    }

    private I18n() {}

    public static void setLocale(Locale newLocale) {
        locale = newLocale;
        reloadBundle();
    }

    public static Locale getLocale() {
        return locale;
    }

    public static String t(String key) {
        if (bundle == null) return "??" + key + "??";
        try {
            return bundle.getString(key);
        } catch (MissingResourceException ex) {
            return "??" + key + "??";
        }
    }

    private static void reloadBundle() {
        try {
            bundle = ResourceBundle.getBundle("location.messages", locale);
            log.info("ResourceBundle loaded: locale={}", locale);
        } catch (MissingResourceException ex) {
            bundle = null;
            log.error("ResourceBundle NOT found. Check Resources Root. locale={}", locale, ex);
        }
    }
}
