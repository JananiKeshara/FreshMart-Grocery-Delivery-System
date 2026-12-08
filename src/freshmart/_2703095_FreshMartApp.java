package freshmart;

import freshmart.ui._2703095_AppContext;
import freshmart.ui._2703095_InputReader;
import freshmart.ui._2703095_MainMenu;

/**
 * FreshMart Grocery Delivery System - command line application.
 * Use this class to start the system
 **/
public class _2703095_FreshMartApp {

    public static void main(String[] args) {
        try {
            _2703095_AppContext context = new _2703095_AppContext("data");
            new _2703095_MainMenu(context, new _2703095_InputReader()).run();
        } catch (Exception e) {
            System.out.println("The system could not start: " + e.getMessage());
        }
    }
}