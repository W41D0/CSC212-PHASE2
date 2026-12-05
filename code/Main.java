//Walid Halabi 446109612
import java.util.Scanner;

public class Main
{
    private static IRideSharingSystem system = new RideSharingSystem();
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args)
    {        
        //CSV loading
        int riders = system.loadRidersFromCSV("riders_100.csv");
        int drivers = system.loadDriversFromCSV("drivers_30.csv");
        int rides = system.loadRidesFromCSV("rides_40.csv");

        //prints loads
        printLoadResult("Riders", riders);
        printLoadResult("Drivers", drivers);
        printLoadResult("Rides", rides);
        
        boolean isExit = false;

        while (!isExit) 
        { 
            printMenu();
            try
            {
                int userChoice = Integer.parseInt(input.nextLine());
                switch(userChoice) 
                {
                    case 1: listAllRiders(); break;
                    case 2: findRiderById(); break;
                    case 3: searchRidersByCity(); break;
                    case 4: listRidesAlphabetically(); break;
                    case 5: showSchedule(); break;
                    case 6: printIndexDetails(); break;
                    case 7: addRider(); break;
                    case 8: ridesInTimeRange(); break;
                    case 9: findDriversWithVehicleType(); break;
                    case 10: addRide(); break;
                    case 11: cancelRide(); break;
                    case 12: removeRider(); break;
                    case 0:
                        isExit = true;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Choose a number from 1-12, or 0 to exit");
                }
            }
            catch (IllegalArgumentException e)
            {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
        

        input.close();
    }


    //----------------------HELPER METHODS-------------------------

    // checks for error, then prints result
    private static void printLoadResult(String label, int count)
    {
        if (count == -1)
            System.out.println(label + ": file could not be opened");
        else
            System.out.println(label + " loaded: " + count);
    }

    // Prints the menu, numbered exactly as in the assignment
    private static void printMenu()
    {
        System.out.println("\n===== Ride Sharing System =====");
        System.out.println("1. List all riders.");
        System.out.println("2. Search for a rider by ID.");
        System.out.println("3. Search for riders by home city.");
        System.out.println("4. List all rides alphabetically by pickup location.");
        System.out.println("5. Show the schedule of a rider or a driver.");
        System.out.println("6. Show the size and height of each index.");
        System.out.println("7. Add a rider.");
        System.out.println("8. List the rides whose pickup time falls in a given range.");
        System.out.println("9. Find the available drivers of a given vehicle type for a given time slot.");
        System.out.println("10. Add a ride.");
        System.out.println("11. Cancel a ride.");
        System.out.println("12. Remove a rider.");
        System.out.println("0. Exit the program.");
        System.out.print("Enter your choice: ");
    }

    //prints lists
    private static <T> void printList(LinkedList<T> list)
    {
        if (list == null || list.empty()) 
        {
            System.out.println("No results found.");
            return;
        }
        list.findFirst();
        while (!list.last()) 
        {
            System.out.println(list.retrieve().toString());
            list.findNext();
        }
        System.out.println(list.retrieve().toString());
    }

    // Convert user input to DateTime
    public static IDateTime readDateTime(String text) 
    {

        String[] parts = text.split(" ", -1);

        if (parts.length != 2)
            throw new IllegalArgumentException("Date must be in the format MM/DD/YYYY HH:MM");

        String[] date = parts[0].split("/", -1);
        String[] time = parts[1].split(":", -1);

        if (date.length != 3 || time.length != 2)
            throw new IllegalArgumentException("Date must be in the format MM/DD/YYYY HH:MM");

        int month = Integer.parseInt(date[0]);
        int day = Integer.parseInt(date[1]);
        int year = Integer.parseInt(date[2]);

        int hour = Integer.parseInt(time[0]);
        int minute = Integer.parseInt(time[1]);

        return new DateTime(year, month, day, hour, minute);
    }

    //----------OPTIONS-----------------------------------

    //1
    private static void listAllRiders()
    {
        printList(system.getAllRiders());
    }

    //2
    private static void findRiderById()
    {
        System.out.print("Enter Rider ID: ");
        int riderId = Integer.parseInt(input.nextLine());

        IRider rider = system.searchRiderById(riderId);

        if (rider == null)
            System.out.println("No rider found.");
        else
            System.out.println(rider);
            
        System.out.println("Number of key comparisons: " + system.nbKeyCompRiderById(riderId));
    }

    //3
    private static void searchRidersByCity()
    {
        System.out.print("Enter Home City: ");
        String homeCity = input.nextLine().trim();

        printList(system.searchRidersByHomeCity(homeCity));
    }

    //4
    private static void listRidesAlphabetically()
    {
        printList(system.getAllRidesAlphabetically());
    }

    //5
    private static void showSchedule()
    {
        System.out.print("Driver or Rider? \ntype r or d: ");
        String typeInput = input.nextLine().trim();

        if (typeInput.isEmpty())
        {
            System.out.println("Invalid Type. Choose r or d");
            return;
        }
        char type = typeInput.charAt(0);

        if (type != 'r' && type != 'R' && type != 'd' && type != 'D')
        {
            System.out.println("Invalid Type. Choose r or d");
            return;
        }

        System.out.print("Enter ID: ");
        int id = Integer.parseInt(input.nextLine());

        // riders and drivers are both IPerson, so the schedule is read the same way
        IPerson person;
        if (type == 'r' || type == 'R')
            person = system.searchRiderById(id);
        else
            person = system.searchDriverById(id);

        if (person == null)
        {
            System.out.println("No person found with ID " + id);
            return;
        }

        printList(person.getSchedule().inOrder());
    }

    //6
    private static void printIndexDetails()
    {
        for (IndexName i : IndexName.values())
        {
            int size = system.indexSize(i);
            int height = system.indexHeight(i);
            int minHeight = (int) Math.ceil(Math.log(size + 1) / Math.log(2)); // log2(n + 1) rounded up

            System.out.println("===" + i + "===");
            System.out.println("size: " + size);
            System.out.println("height: " + height);
            System.out.println("minimum height: " + minHeight);
        }
    }

    //7
    private static void addRider()
    {
        System.out.print("Enter Rider ID: ");
        int id = Integer.parseInt(input.nextLine().trim());

        System.out.print("Enter Full Name: ");
        String name = input.nextLine().trim();

        System.out.print("Enter Email: ");
        String email = input.nextLine().trim();

        System.out.print("Enter Phone Number (10 digits): ");
        String phoneNumber = input.nextLine().trim();

        System.out.print("Enter Home City: ");
        String homeCity = input.nextLine().trim();

        IRider rider = new Rider(id, name, email, phoneNumber, homeCity);
        boolean success = system.addRider(rider);

        if (!success)
        {
            System.out.println("Error! Couldnt add rider.");
            return;
        }

        System.out.println("Successfully added rider.");
    }

    //8
    private static void ridesInTimeRange()
    {
        System.out.print("Type the starting time as MM/DD/YYYY HH:MM (Example: 01/09/2026 17:24): ");
        IDateTime from = readDateTime(input.nextLine().trim());

        System.out.print("Type the ending time as MM/DD/YYYY HH:MM (Example: 01/09/2026 17:24): ");
        IDateTime to = readDateTime(input.nextLine().trim());

        printList(system.searchRidesByPickupTimeRange(from, to));
    }

    //9
    private static void findDriversWithVehicleType()
    {
        //time slot ask
        System.out.print("Type the starting time as MM/DD/YYYY HH:MM (Example: 01/09/2026 17:24): ");
        IDateTime from = readDateTime(input.nextLine().trim());

        System.out.print("Type the ending time as MM/DD/YYYY HH:MM (Example: 01/09/2026 17:24): ");
        IDateTime to = readDateTime(input.nextLine().trim());

        ITimeSlot slot = new TimeSlot(from, to);

        //vehicle type ask
        System.out.print("1. SEDAN \n2. LUXURY SEDAN \n3. SUV \n4. VAN \nChoose the Vehicle type you want: ");
        int typeAnswer = Integer.parseInt(input.nextLine().trim());

        VehicleType type;
        switch (typeAnswer) 
        {
            case 1: type = VehicleType.SEDAN; break;
            case 2: type = VehicleType.LUXURY_SEDAN; break;
            case 3: type = VehicleType.SUV; break;
            case 4: type = VehicleType.VAN; break;
            default:
                System.out.println("Invalid Choice. Must choose between 1 - 4");
                return;
        }

        printList(system.findAvailableDrivers(slot, type));

    }

    //10
    private static void addRide()
    {
        //ask which one
        System.out.print("1. Private. \n2. Shared \nPrivate or Shared?: ");
        int rideChoice = Integer.parseInt(input.nextLine().trim());
        
        //invalid choice check
        if(rideChoice != 1 && rideChoice != 2)
        {
            System.out.println("Invalid Choice. Choose 1 or 2.");
            return;
        }

        int rideId;

        //ask driver
        System.out.print("Enter Pickup Location: ");
        String pickupLocation = input.nextLine().trim();

        //ask driver
        System.out.print("Enter Dropoff Location: ");
        String dropoffLocation = input.nextLine().trim();

        //ask time slot
        System.out.print("Type the starting time as MM/DD/YYYY HH:MM (Example: 01/09/2026 17:24): ");
        IDateTime from = readDateTime(input.nextLine().trim());

        System.out.print("Type the ending time as MM/DD/YYYY HH:MM (Example: 01/09/2026 17:24): ");
        IDateTime to = readDateTime(input.nextLine().trim());

        ITimeSlot slot = new TimeSlot(from, to);

        //ask driver
        System.out.print("Enter driver ID (Must Exist): ");
        int driverId = Integer.parseInt(input.nextLine().trim());

        //ask private ride 
        if (rideChoice == 1)
        {
            System.out.print("Enter rider ID (Must Exist): ");
            int riderId = Integer.parseInt(input.nextLine().trim());

            rideId = system.schedulePrivateRide(pickupLocation, dropoffLocation, slot, riderId, driverId);
        }
        //ask shared ride
        else 
        {
            System.out.print("How many Riders? (minimum 2): ");
            int riderAmmount = Integer.parseInt(input.nextLine().trim());

            if (riderAmmount < 2)
            {
                System.out.println("Invalid ammount. Must be atleast 2 or greater.");
                return;
            }

            int[] riderList = new int[riderAmmount];
            
            for (int i = 0; i < riderAmmount; i++)
            {
                System.out.print("Enter rider ID (Must Exist): ");
                int riderId = Integer.parseInt(input.nextLine().trim());
                
                riderList[i] = riderId;
            }

            rideId = system.scheduleSharedRide(pickupLocation, dropoffLocation, slot, riderList, driverId);
        }

        //success check
        if (rideId == -1)
        {
            System.out.println("Ride could not be scheduled.");
            return;
        }
       
        System.out.println("Ride successully booked.");
        System.out.println("Ride ID: " + rideId);
    }

    //11
    private static void cancelRide()
    {
        System.out.print("Enter ride ID: ");
        int rideId = Integer.parseInt(input.nextLine().trim());

        boolean success = system.cancelRide(rideId);

        if (!success)
        {
            System.out.println("There is no Ride with that ID.");
            return;
        }

        System.out.println("Successfully cancelled Ride.");
    }

    //12
    private static void removeRider()
    {
        System.out.print("Enter rider ID: ");
        int riderId = Integer.parseInt(input.nextLine().trim());

        boolean success = system.removeRider(riderId);

        if (!success)
        {
            System.out.println("There is no Rider with that ID.");
            return;
        }

        System.out.println("Successfully removed Rider.");
    }

    // 1. List all riders.
    // 2. Search for a rider by ID, and show the number of key comparisons the search made.
    // 3. Search for riders by home city.
    // 4. List all rides alphabetically by pickup location.
    // 5. Show the schedule of a rider or a driver (ask which, then the ID), in time order. Print the rides in the person's getSchedule() BST.
    // 6. Show the size, the height, and the smallest possible height log₂(n + 1) of each of the nine indexes.
    // 7. Add a rider.
    // 8. List the rides whose pickup time falls in a given range.
    // 9. Find the available drivers of a given vehicle type for a given time slot.
    // 10. Add a ride (ask whether it's private or shared, then prompt accordingly).

    // 11. Cancel a ride (ask for the ride ID).
    // 12. Remove a rider (and cascade to their rides).
    // 0. Exit the program.
}
