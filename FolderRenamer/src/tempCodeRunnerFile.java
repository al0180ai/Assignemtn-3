import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Scanner;

public class FolderRenamer {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter folder path: ");
        String folderPath = scanner.nextLine().trim();

        File root = new File(folderPath);
        if (!root.exists() || !root.isDirectory()) {
            System.out.println("Error: Invalid folder path.");
            return;
        }

        System.out.println("Choose naming style:");
        System.out.println("1. PascalCase");
        System.out.println("2. camelCase");
        System.out.println("3. kebab-case");
        System.out.println("4. snake_case");
        System.out.print("Enter number (1-4): ");

        String choice = scanner.nextLine().trim();
        NamingStyle style;

        switch (choice) {
            case "1" -> style = NamingStyle.PASCAL_CASE;
            case "2" -> style = NamingStyle.CAMEL_CASE;
            case "3" -> style = NamingStyle.KEBAB_CASE;
            case "4" -> style = NamingStyle.SNAKE_CASE;
            default -> {
                System.out.println("Invalid choice.");
                return;
            }
        }

        System.out.println("Renaming in progress...");
        renameRecursively(root, style);
        System.out.println("Done.");
    }

    private static void renameRecursively(File directory, NamingStyle style) {
        File[] items = directory.listFiles();
        if (items == null)
            return;

        // Rename children first (bottom-up)
        for (File item : items) {
            if (item.isDirectory()) {
                renameRecursively(item, style);
            }
        }

        // Then rename this directory’s children
        for (File item : items) {
            String newName = convertName(item.getName(), style);
            if (!item.getName().equals(newName)) {
                File newFile = new File(item.getParentFile(), newName);
                try {
                    Path source = item.toPath();
                    Path target = newFile.toPath();
                    Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
                } catch (Exception e) {
                    System.out.println("Failed to rename: " + item.getAbsolutePath());
                }
            }
        }
    }

    private static String convertName(String original, NamingStyle style) {
        String name = original;
        String extension = "";

        int dotIndex = name.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < name.length() - 1) {
            extension = name.substring(dotIndex);
            name = name.substring(0, dotIndex);
        }

        String[] parts = name
                .replaceAll("([a-z])([A-Z])", "$1 $2")
                .replaceAll("[^a-zA-Z0-9]+", " ")
                .trim()
                .split("\\s+");

        if (parts.length == 0)
            return original;

        StringBuilder sb = new StringBuilder();
        switch (style) {
            case PASCAL_CASE -> {
                for (String part : parts)
                    sb.append(capitalize(part.toLowerCase(Locale.ROOT)));
            }
            case CAMEL_CASE -> {
                sb.append(parts[0].toLowerCase(Locale.ROOT));
                for (int i = 1; i < parts.length; i++)
                    sb.append(capitalize(parts[i].toLowerCase(Locale.ROOT)));
            }
            case KEBAB_CASE -> {
                for (int i = 0; i < parts.length; i++) {
                    if (i > 0)
                        sb.append("-");
                    sb.append(parts[i].toLowerCase(Locale.ROOT));
                }
            }
            case SNAKE_CASE -> {
                for (int i = 0; i < parts.length; i++) {
                    if (i > 0)
                        sb.append("_");
                    sb.append(parts[i].toLowerCase(Locale.ROOT));
                }
            }
        }

        return sb.toString() + extension;
    }

    private static String capitalize(String str) {
        if (str.isEmpty())
            return str;
        return str.substring(0, 1).toUpperCase(Locale.ROOT) + str.substring(1);
    }

    private enum NamingStyle {
        PASCAL_CASE, CAMEL_CASE, KEBAB_CASE, SNAKE_CASE
    }
}
