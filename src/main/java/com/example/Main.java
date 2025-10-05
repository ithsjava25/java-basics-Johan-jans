package com.example;

import com.example.api.ElpriserAPI;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {

        // Kolla om användaren inte skrev några kommandon
        if (args.length == 0) {
            Help();
            return;
        }

        // Kolla om användaren vill ha hjälp
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--help")) {
                Help();
                return;
            }
        }

        // Variabler för att komma ihåg vad användaren vill
        String zon = null;
        String datum = null;
        boolean sorterad = false;
        String laddning = null;

        // Läs alla kommandon som användaren skrev
        for (int i = 0; i < args.length; i++) {
            String command = args[i];

            if (command.equals("--zone")) {
                // Nästa ord är zonen
                if (i + 1 < args.length) {
                    zon = args[i + 1];
                    i++; // Hoppa över nästa ord eftersom vi redan läste det
                }
            } else if (command.equals("--date")) {
                // Nästa ord är datumet
                if (i + 1 < args.length) {
                    datum = args[i + 1];
                    i++;
                }
            } else if (command.equals("--sorted")) {
                sorterad = true;
            } else if (command.equals("--charging")) {
                // Nästa ord är laddningstiden
                if (i + 1 < args.length) {
                    laddning = args[i + 1];
                    i++;
                }
            }
        }

        // Kolla om zon saknas
        if (zon == null) {
            System.out.println("Ogiltig zon: Zon måste anges. Använd --zone SE1/SE2/SE3/SE4");
            Help();
            return;
        }

        // Kolla om zonen är rätt
        if (!zon.equals("SE1") && !zon.equals("SE2") && !zon.equals("SE3") && !zon.equals("SE4")) {
            System.out.println("Ogiltig zon: " + zon + ". Använd SE1, SE2, SE3 eller SE4");
            return;
        }

        // Bestäm vilket datum vi ska kolla
        LocalDate valtDatum;
        if (datum == null) {
            // Om inget datum angavs, använd idag
            valtDatum = LocalDate.now();
        } else {
            // Försök läsa datumet
            try {
                valtDatum = LocalDate.parse(datum);
            } catch (Exception e) {
                System.out.println("Ogiltigt datum: " + datum + ". Använd formatet YYYY-MM-DD");
                return;
            }
        }

        // Hämta elpriserna från API:et
        ElpriserAPI api = new ElpriserAPI(false);
        ElpriserAPI.Prisklass prisklass = ElpriserAPI.Prisklass.valueOf(zon);
        List<ElpriserAPI.Elpris> priser = api.getPriser(valtDatum, prisklass);

        // Kolla om vi fick några priser
        if (priser.isEmpty()) {
            System.out.println("Inga priser hittades för " + valtDatum + " i zon " + zon);
            return;
        }

        // Visa det användaren vill se
        if (laddning != null) {
            hittaBastaLaddningstid(priser, laddning, valtDatum, api, zon);
        } else if (sorterad) {
            visaSorteradePriser(priser);
        } else {
            visaPrisInformation(priser);
        }
    }

    // Visar hjälptexten
    private static void Help() {
        System.out.println("Usage: java Main [options]");
        System.out.println("Användning: java Main [options]");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  --zone SE1|SE2|SE3|SE4    Välj elpriszon (måste anges)");
        System.out.println("  --date YYYY-MM-DD         Välj datum (idag om inget anges)");
        System.out.println("  --sorted                  Visa priser sorterade från billigast till dyrast");
        System.out.println("  --charging 2h|4h|8h       Hitta bästa tid att ladda elbil");
        System.out.println("  --help                    Visa denna hjälp");
        System.out.println();
        System.out.println("Zoner: SE1, SE2, SE3, SE4");
        System.out.println();
        System.out.println("Exempel:");
        System.out.println("  java Main --zone SE3 --date 2025-09-04");
        System.out.println("  java Main --zone SE1 --sorted");
        System.out.println("  java Main --zone SE2 --charging 4h");
    }

    // Visar vanlig prisinformation
    private static void visaPrisInformation(List<ElpriserAPI.Elpris> priser) {
        // Hitta det billigaste och dyraste priset
        double billigastPris = 1000000; // Ett jättestort nummer
        double dyrastPris = -1000000;   // Ett jättelitet nummer
        double totaltPris = 0;
        LocalTime billigastTid = null;
        LocalTime dyrastTid = null;

        // Gå igenom alla priser
        for (ElpriserAPI.Elpris pris : priser) {
            // Omvandla till öre
            double ore = pris.sekPerKWh() * 100;
            totaltPris = totaltPris + ore;

            // Kolla om detta är det billigaste hittills
            if (ore < billigastPris) {
                billigastPris = ore;
                billigastTid = pris.timeStart().toLocalTime();
            }

            // Kolla om detta är det dyraste hittills
            if (ore > dyrastPris) {
                dyrastPris = ore;
                dyrastTid = pris.timeStart().toLocalTime();
            }
        }

        // Räkna ut medelpriset
        double medelPris = totaltPris / priser.size();

        // Gör så att decimalerna visas med komma istället för punkt
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("sv-SE"));
        DecimalFormat formaterare = new DecimalFormat("0.00", symbols);

        // Skriv ut resultatet
        System.out.println("Sammanfattning:");
        System.out.println("Lägsta pris: " + formateraTid(billigastTid) + " - " + formaterare.format(billigastPris) + " öre");
        System.out.println("Högsta pris: " + formateraTid(dyrastTid) + " - " + formaterare.format(dyrastPris) + " öre");
        System.out.println("Medelpris: " + formaterare.format(medelPris) + " öre");
        System.out.println();

        // Visa alla timpriser
        System.out.println("Alla priser:");
        for (ElpriserAPI.Elpris pris : priser) {
            double ore = pris.sekPerKWh() * 100;
            LocalTime start = pris.timeStart().toLocalTime();
            LocalTime end = pris.timeEnd().toLocalTime();
            System.out.println(formateraTidRange(start, end) + " " + formaterare.format(ore) + " öre");
        }
    }

    // Visar priser sorterade från billigast till dyrast
    private static void visaSorteradePriser(List<ElpriserAPI.Elpris> priser) {
        // Gör en kopia av listan så vi inte ändrar originalet
        List<ElpriserAPI.Elpris> sorteradLista = new ArrayList<ElpriserAPI.Elpris>();
        for (ElpriserAPI.Elpris pris : priser) {
            sorteradLista.add(pris);
        }

        // Sortera listan från billigast till dyrast
        Collections.sort(sorteradLista, new Comparator<ElpriserAPI.Elpris>() {
            public int compare(ElpriserAPI.Elpris a, ElpriserAPI.Elpris b) {
                if (a.sekPerKWh() < b.sekPerKWh()) {
                    return -1;
                } else if (a.sekPerKWh() > b.sekPerKWh()) {
                    return 1;
                } else {
                    return 0;
                }
            }
        });

        // Gör så att decimalerna visas med komma
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("sv-SE"));
        DecimalFormat formaterare = new DecimalFormat("0.00", symbols);

        // Skriv ut de sorterade priserna
        System.out.println("Priser sorterade från billigast till dyrast:");
        for (ElpriserAPI.Elpris pris : sorteradLista) {
            double ore = pris.sekPerKWh() * 100;
            LocalTime start = pris.timeStart().toLocalTime();
            LocalTime end = pris.timeEnd().toLocalTime();
            System.out.println(formateraTidRange(start, end) + " " + formaterare.format(ore) + " öre");
        }
    }

    // Hittar bästa tiden att ladda bilen
    private static void hittaBastaLaddningstid(List<ElpriserAPI.Elpris> dagensPriser, String laddningstid,
                                               LocalDate startDatum, ElpriserAPI api, String zon) {
        // Räkna ut hur många timmar vi ska ladda
        int antalTimmar;
        if (laddningstid.equals("2h")) {
            antalTimmar = 2;
        } else if (laddningstid.equals("4h")) {
            antalTimmar = 4;
        } else if (laddningstid.equals("8h")) {
            antalTimmar = 8;
        } else {
            System.out.println("Fel: " + laddningstid + " är inte giltig. Använd 2h, 4h eller 8h");
            return;
        }

        // Samla alla priser (både idag och imorgon)
        List<ElpriserAPI.Elpris> allaPriser = new ArrayList<ElpriserAPI.Elpris>();
        for (ElpriserAPI.Elpris pris : dagensPriser) {
            allaPriser.add(pris);
        }

        // Hämta morgondagens priser också
        LocalDate morgondagen = startDatum.plusDays(1);
        List<ElpriserAPI.Elpris> morgondagensPriser = api.getPriser(morgondagen, ElpriserAPI.Prisklass.valueOf(zon));
        for (ElpriserAPI.Elpris pris : morgondagensPriser) {
            allaPriser.add(pris);
        }

        // Hitta den bästa tiden att börja ladda
        double bastaMedelpriset = 1000000; // Ett jättestort nummer
        int bastaStartIndex = -1; // Kommer ihåg vilken timme vi ska börja på

        // Kolla alla möjliga starttider
        for (int startIndex = 0; startIndex <= allaPriser.size() - antalTimmar; startIndex++) {
            double summa = 0;

            // Räkna ihop priserna för de närmsta timmarna
            for (int i = 0; i < antalTimmar; i++) {
                double pris = allaPriser.get(startIndex + i).sekPerKWh();
                summa = summa + pris;
            }

            // Räkna ut medelpriset för dessa timmar
            double medelpris = summa / antalTimmar;

            // Kolla om detta är det bästa hittills
            if (medelpris < bastaMedelpriset) {
                bastaMedelpriset = medelpris;
                bastaStartIndex = startIndex;
            }
        }

        // Kolla om vi hittade en bra tid
        if (bastaStartIndex == -1) {
            System.out.println("Kunde inte hitta någon bra laddningstid på " + antalTimmar + " timmar.");
            return;
        }

        // Gör så att decimalerna visas med komma
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("sv-SE"));
        DecimalFormat formaterare = new DecimalFormat("0.00", symbols);

        // Ta reda på vilken tid vi ska börja
        LocalTime startTid = allaPriser.get(bastaStartIndex).timeStart().toLocalTime();

        // Skriv ut resultatet
        System.out.println("Bästa tiden att ladda " + antalTimmar + " timmar:");
        System.out.println("Påbörja laddning: kl " + startTid.toString().replace(":00", "") + ":00");
        System.out.println("Medelpris för fönster: " + formaterare.format(bastaMedelpriset * 100) + " öre");

        // Visa vilka timmar som ingår
        System.out.print("Timmar: ");
        for (int i = 0; i < antalTimmar; i++) {
            LocalTime tid = allaPriser.get(bastaStartIndex + i).timeStart().toLocalTime();
            System.out.print(tid.toString().replace(":00", ""));
            if (i < antalTimmar - 1) {
                System.out.print(", ");
            }
        }
        System.out.println();
    }

    // Gör om en tid till formatet "00-01"
    private static String formateraTid(LocalTime tid) {
        if (tid == null) {
            return "N/A";
        }
        int timme = tid.getHour();
        return String.format("%02d-%02d", timme, timme + 1);
    }

    // Gör om start och sluttid till formatet "00-01"
    private static String formateraTidRange(LocalTime start, LocalTime end) {
        return String.format("%02d-%02d", start.getHour(), end.getHour());
    }
}