import java.io.File;
import java.util.Scanner;

public class Main {

    private static File findExecutable(String command) {
        String path = System.getenv("PATH");
        String[] directories = path.split(File.pathSeparator);

        for (String dir : directories) {
            File file = new File(dir, command);

            if (file.exists() && file.isFile() && file.canExecute()) {
                return file;
            }
        }

        return null;
    }

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);
        File currentDirectory = new File(System.getProperty("user.dir"));

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            if (input.equals("exit")) {
                break;
            }

            else if (input.startsWith("echo ")) {
                System.out.println(input.substring(5));
            }

            else if (input.equals("pwd")){
                System.out.println(currentDirectory.getAbsolutePath());
            }
            else if (input.startsWith("cd ")) {

                String path = input.substring(3).trim();

                File target;

               if (path.startsWith("~")) {
                  path = System.getenv("HOME") + path.substring(1);
                 target = new File(path);
               } else {
                  target = new File(path);

               if (!target.isAbsolute()) {
                target = new File(currentDirectory, path);
                 }
                }

                if (target.exists() && target.isDirectory()) {
                    currentDirectory = target.getCanonicalFile();
                } else {
                System.out.println("cd: " + path + ": No such file or directory");
                   }
                  }

            else if (input.startsWith("type ")) {

                String command = input.substring(5);

                if (command.equals("echo")
                        || command.equals("exit")
                        || command.equals("type")
                        || command.equals("pwd")
                        || command.equals("cd")) {

                    System.out.println(command + " is a shell builtin");

                } else {

                    File executable = findExecutable(command);

                    if (executable != null) {
                        System.out.println(command + " is " +
                                executable.getAbsolutePath());
                    } else {
                        System.out.println(command + ": not found");
                    }
                }
            }

            else {

                String[] parts = input.split(" ");
                String command = parts[0];

                File executable = findExecutable(command);

                if (executable != null) {

                    Process process = new ProcessBuilder(parts)
                            .directory(currentDirectory)
                            .redirectErrorStream(true)
                            .start();

                    process.getInputStream().transferTo(System.out);
                    process.waitFor();

                } else {
                    System.out.println(command + ": command not found");
                }
            }
        }

        scanner.close();
    }
}