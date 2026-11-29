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

        System.out.print("Equipment you have (comma separated, or 'none'): ");
        Set<String> equipment = parseList(sc.nextLine());

        System.out.print("Ingredients you already have (comma separated, or 'none'): ");
        Set<String> have = parseList(sc.nextLine());

        // 3. Filter, then rank by how many ingredients the user already has
        List<Recipe> matches = recipes.stream()
                .filter(r -> r.proteinGrams >= minProtein)
                .filter(r -> r.prepMinutes <= maxTime)
                .filter(r -> equipment.containsAll(r.equipment))
                .sorted(Comparator.comparingInt((Recipe r) -> countOwned(r, have)).reversed())
                .collect(Collectors.toList());

        // 4. Print results
        if (matches.isEmpty()) {
            System.out.println("\nNo recipes match. Try lowering protein or raising time.");
            return;
        }

        System.out.println("\nRecipes that match:");
        for (Recipe r : matches) {
            List<String> missing = new ArrayList<>();
            for (Ingredient i : r.ingredients) {
                if (!have.contains(i.name)) missing.add(i.name);
            }
            System.out.println("\n" + r.name + " (" + r.prepMinutes + " min, " + r.proteinGrams + "g protein)");
            System.out.println("  Need to buy: " + (missing.isEmpty() ? "nothing!" : String.join(", ", missing)));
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