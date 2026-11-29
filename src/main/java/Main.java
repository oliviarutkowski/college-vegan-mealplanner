import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class Main {
    public static void main(String[] args) throws IOException {
        // 1. Load recipes
        Type listType = new TypeToken<List<Recipe>>() {}.getType();
        List<Recipe> recipes;
        try (Reader reader = Files.newBufferedReader(Path.of("data/recipes.json"))) {
            recipes = new Gson().fromJson(reader, listType);
        }

        // 2. Ask the user
        Scanner sc = new Scanner(System.in);

        System.out.print("Minimum protein (grams): ");
        int minProtein = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Max prep time (minutes): ");
        int maxTime = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Max budget per recipe (dollars): ");
        double budget = Double.parseDouble(sc.nextLine().trim().replace("$", ""));

        System.out.print("Equipment you have (comma separated, or 'none'): ");
        Set<String> equipment = parseList(sc.nextLine());

        System.out.print("Ingredients you already have (comma separated, or 'none'): ");
        Set<String> have = parseList(sc.nextLine());

        // 3. Filter, then rank by how many ingredients the user already has
        List<Recipe> matches = recipes.stream()
                .filter(r -> r.proteinGrams >= minProtein)
                .filter(r -> r.prepMinutes <= maxTime)
                .filter(r -> r.costEstimate <= budget)
                .filter(r -> equipment.containsAll(r.equipment))
                .sorted(Comparator.comparingInt((Recipe r) -> countOwned(r, have)).reversed())
                .collect(Collectors.toList());

        // 4. Build the results text (printed to the terminal AND saved to a file)
        if (matches.isEmpty()) {
            System.out.println("\nNo recipes match. Try lowering protein, raising time, or raising budget.");
            return;
        }

        StringBuilder out = new StringBuilder();
        out.append("Recipes that match:\n");
        for (Recipe r : matches) {
            List<String> missing = new ArrayList<>();
            for (Ingredient i : r.ingredients) {
                if (!have.contains(i.name)) missing.add(i.name);
            }
            out.append("\n").append(r.name)
               .append(" (").append(r.prepMinutes).append(" min, ")
               .append(r.proteinGrams).append("g protein, about $")
               .append(String.format("%.2f", r.costEstimate)).append(")\n");
            out.append("  Need to buy: ")
               .append(missing.isEmpty() ? "nothing!" : String.join(", ", missing))
               .append("\n");
        }

        System.out.println("\n" + out);

        // 5. Export to a text file
        System.out.print("Save these results to a file? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            Path file = Path.of("data/mealplan.txt");
            Files.writeString(file, out.toString());
            System.out.println("Saved to " + file);
        }
    }

    static int countOwned(Recipe r, Set<String> have) {
        int count = 0;
        for (Ingredient i : r.ingredients) {
            if (have.contains(i.name)) count++;
        }
        return count;
    }

    static Set<String> parseList(String line) {
        return Arrays.stream(line.split(","))
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty() && !s.equals("none"))
                .collect(Collectors.toSet());
    }
}