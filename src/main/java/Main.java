import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class Main {
    public static void main(String[] args) throws Exception {
       // Load recipes from the JSON file into a recipe list
        Reader reader = Files.newBufferedReader(Path.of("data/recipes.json"));
        List<Recipe> recipes = new Gson().fromJson(reader, new TypeToken<List<Recipe>>() {}.getType());
        reader.close();

       //ask the user for their preferences
        Scanner sc = new Scanner(System.in);

        System.out.print("Minimum protein (grams): ");
        int minProtein = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Max prep time (minutes): ");
        int maxTime = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Max budget per recipe (dollars): ");
        double budget = Double.parseDouble(sc.nextLine().trim().replace("$", ""));

        System.out.print("Equipment you have (comma separated, or 'none'): ");
        List<String> equipment = toList(sc.nextLine());

        System.out.print("Ingredients you already have (comma separated, or 'none'): ");
        List<String> have = toList(sc.nextLine());

        //check each recipe against the user's preferences and print the results
        String results = "";
        for (Recipe r : recipes) {
            boolean matches = r.proteinGrams >= minProtein
                    && r.prepMinutes <= maxTime
                    && r.costEstimate <= budget
                    && equipment.containsAll(r.equipment);

            if (!matches) {
                continue; //skip this recipe if it doesn't match the user's preferences
            }

           
            List<String> missing = new ArrayList<>();
            for (Ingredient i : r.ingredients) {
                if (!have.contains(i.name)) {
                    missing.add(i.name);
                }
            }

            results += "\n" + r.name + " (" + r.prepMinutes + " min, "
                    + r.proteinGrams + "g protein, about $" + r.costEstimate + ")\n";
            results += "  Need to buy: " + (missing.isEmpty() ? "nothing!" : String.join(", ", missing)) + "\n";
        }

       // Print the results 
        if (results.isEmpty()) {
            System.out.println("\nNo recipes match. Try lowering protein, raising time, or raising budget.");
            return;
        }
        System.out.println("\nRecipes that match:" + results);

        // ask if the user wants to save them to a file, and export
        System.out.print("Save these results to a file? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            Files.writeString(Path.of("data/mealplan.txt"), results);
            System.out.println("Saved to data/mealplan.txt");
        }
    }

   //// Turns "microwave, refrigerator" into a list
    static List<String> toList(String line) {
        List<String> list = new ArrayList<>();
        for (String item : line.split(",")) {
            item = item.trim().toLowerCase();
            if (!item.isEmpty() && !item.equals("none")) {
                list.add(item);
            }
        }
        return list;
    }
}