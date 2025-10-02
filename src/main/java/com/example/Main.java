package com.example;

import com.example.api.ElpriserAPI;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        if (args.length == 0 || containsHelpFlag(args)) {
            showHelp();
            return;
        }


        String zone = null;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--zone":
                    if (i + 1 < args.length) {
                        zone = args[i + 1];
                    } else {
                        System.out.println("Error: --zone requires a value");
                        return;
                    }
                    break;

            }
        }

        System.out.println("Vald zone: " + zone);
    }

    private static boolean containsHelpFlag(String[] args) {
        for (String arg : args) {
            if (arg.equals("--help")) {
                return true;
            }
        }
        return false;
    }

    private static void showHelp() {
        System.out.println("--zone SE1|SE2|SE3|SE4 (required)");
        System.out.println("--date YYYY-MM-DD (optional, defaults to current date)");
        System.out.println("--sorted (optional, to display prices in descending order)");
        System.out.println("--charging 2h|4h|8h (optional, to find optimal charging windows)");
        System.out.println("--help (optional, to display usage information)");
    }
}

//CNTRL + CLICK på ElpriserAP för att se lista på kod som vi kan använda.
//Kör MainTest för att få upp lista på vad vi ska fixa. GL!
//gå in på bibblan, hitta vad vi vill ha, kolla vad