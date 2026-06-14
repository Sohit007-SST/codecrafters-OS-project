import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
         Scanner scanner = new Scanner(System.in);
        while(true){
            System.out.print("$ ");
            String input = scanner.nextLine();
            

            if(input.equals("exit")){
                break;
            }
            else if(input.startsWith("echo")){
                System.out.println(input.substring(5));
            }
            
            else if (input.startsWith("type")){
                String command = input.substring(5);
                
                if (command.equals("echo") || command.equals("exit") || command.equals("type")){
                    System.out.println(command + " is a shell builtin");
                }else  {
                    
                String path = System.getenv("PATH");
                String[] directories = path.split(File.pathSeparator);

                boolean found = false;

                for(String dir : directories){
                    File file = new File(dir, command);

                    if(file.exists() && file.canExecute()){
                        System.out.println((command + " is " + file.getAbsolutePath()));
                        found = true;
                        break;
                    }
                }

                if(!found){
                    System.out.println(command + ": not found");
                }
                }
            }
            else{
                System.out.println(input + ": command not found");String[] parts = input.split(" ");
    String command = parts[0];

    String path = System.getenv("PATH");
    String[] directories = path.split(File.pathSeparator);

    File executable = null;

    for (String dir : directories) {
        File file = new File(dir, command);

        if (file.exists() && file.canExecute()) {
            executable = file;
            break;
        }
    }

    if (executable == null) {
        System.out.println(command + ": command not found");
    } else {

        ProcessBuilder pb = new ProcessBuilder(parts);
        pb.environment().put("PATH", path);

        Process process = pb.start();

        try (Scanner outputScanner =
                     new Scanner(process.getInputStream())) {

            while (outputScanner.hasNextLine()) {
                System.out.println(outputScanner.nextLine());
            }
        }

        process.waitFor();
    }
            }
        }
    }
}
