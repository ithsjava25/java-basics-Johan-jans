package com.example;

import com.example.api.ElpriserAPI;

import java.util.List;

public class Main {
    public static void main(String[] args) {



        ElpriserAPI elpriserAPI = new ElpriserAPI();

        List<ElpriserAPI.Elpris> elPrisLista = elpriserAPI.getPriser(args[0], prisKlassmapper(args[1]));
        System.out.println(elPrisLista);
    }

    public static ElpriserAPI.Prisklass prisKlassmapper(String prisklass){
        if (prisklass.equals("SE1")){
            return ElpriserAPI.Prisklass.SE1;
        }
        else if (prisklass.equals("SE2")) {
            return ElpriserAPI.Prisklass.SE2;
        }
        else if (prisklass.equals("SE3")){
            return ElpriserAPI.Prisklass.SE3;
        }
        else return ElpriserAPI.Prisklass.SE4;
    }
}

//CNTRL + CLICK på ElpriserAP för att se lista på kod som vi kan använda.
//Kör MainTest för att få upp lista på vad vi ska fixa. GL!
//gå in på bibblan, hitta vad vi vill ha, kolla vad