package local.re.screenoff;
public class NotificationTextTest {
 public static void main(String[] args){
  if(!NotificationText.display(2,"com.apple.mobilephone","").isEmpty())throw new AssertionError("Empty locked notification");
  if(!NotificationText.display(2,"com.apple.mobilephone","com.apple.mobilephone").isEmpty())throw new AssertionError("Identifier as title");
  if(!NotificationText.display(0,"x","com.apple.notifications").isEmpty())throw new AssertionError("Identifier leakage");
  if(!NotificationText.display(2,"com.apple.mobilephone","Missed call").equals("Phone: Missed call"))throw new AssertionError("Phone label");
  if(!NotificationText.display(0,"com.vendor.app","Hello").equals("iPhone: Hello"))throw new AssertionError("Unknown app label");
  System.out.println("PASS: locked empty notifications, identifier suppression and readable labels");
 }
}
