package local.re.screenoff;
/** Never expose protocol bundle identifiers as notification copy. */
final class NotificationText {
    static String display(int category,String app,String title){
        String text=AppleProtocol.clean(title,96),id=AppleProtocol.clean(app,160);
        if(text.isEmpty()||text.equals(id)||text.matches("(?i)(com|org|net)\\.[a-z0-9_.-]+"))return "";
        String label="iPhone";
        if(id.equals("com.apple.mobilephone"))label="Phone";
        else if(id.equals("com.apple.MobileSMS"))label="Messages";
        else if(id.equals("com.apple.mobilemail"))label="Mail";
        else if(id.equals("net.whatsapp.WhatsApp"))label="WhatsApp";
        else if(category==2)label="Missed call";
        return label+": "+text;
    }
}
