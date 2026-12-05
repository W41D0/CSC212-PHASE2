//bassam faisal alzahrani 446106881

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {
    private IBST<Integer, IRider> ridersById;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByCity;
    private IBST<Integer, IDriver> driversById;
    private IBST<String, IDriver> driversByPlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByType;
    private IBST<Integer, IRide> ridesById;
    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;
    private int nextRideId;

    public RideSharingSystem() {
        ridersById = new BST<>();
        ridersByName = new BST<>();
        ridersByCity = new BST<>();
        driversById = new BST<>();
        driversByPlate = new BST<>();
        driversByType = new BST<>();
        ridesById = new BST<>();
        ridesByPickupLocation = new BST<>();
        ridesByPickupTime = new BST<>();
        nextRideId = 1;
    }

    public int loadRidersFromCSV(String ridersFilePath) { // O (h * n)

        if (ridersFilePath == null)
            return -1;
        Scanner input;
        try {
            input = new Scanner(new File(ridersFilePath));
        } catch (FileNotFoundException e) {
            return -1;// file can't be opened
        }
        int count = 0;
        while (input.hasNextLine()) {
            String line = input.nextLine();
            try {
                String[] data = line.split(",", -1);
                if (data.length == 5) {
                    int id = Integer.parseInt(data[0].trim());
                    String name = data[1].trim();
                    String email = data[2].trim();
                    String phone = data[3].trim();
                    String city = data[4].trim();
                    Rider rider = new Rider(id, name, email, phone, city);
                    if (addRider(rider))
                        count++;
                }
            } catch (IllegalArgumentException e) {
            } // no need skip
        }
        input.close();
        return count;
    }

    // Loads drivers from a CSV file. Bad lines are skipped.
    // Returns the number of drivers added, or -1 if the file cannot be opened.
    public int loadDriversFromCSV(String driversFilePath) { // O(n * h)
        if (driversFilePath == null) // no path given
            return -1;

        Scanner input; // reads the file line by line
        try {
            input = new Scanner(new File(driversFilePath)); // open the file
        } catch (FileNotFoundException e) {
            return -1; // file can't be opened
        }

        int count = 0; // how many drivers were added
        while (input.hasNextLine()) { // repeat for every line
            String line = input.nextLine(); // take the next line
            try {
                String[] data = line.split(",", -1); // cut the line at each comma
                if (data.length == 5) { // only lines with 5 fields
                    int id = Integer.parseInt(data[0].trim()); // text -> number
                    String name = data[1].trim();
                    String phone = data[2].trim();
                    String plate = data[3].trim();
                    VehicleType type = VehicleType.valueOf(data[4].trim()); // text -> enum
                    Driver driver = new Driver(id, name, phone, plate, type);
                    if (addDriver(driver)) // false if ID or plate repeats
                        count++; // count only the added ones
                }
            } catch (IllegalArgumentException e) {
                // no need
            }
        }
        input.close(); // close the file
        return count;
    }

    // Schedules each line with schedulePrivateRide/scheduleSharedRide, in file
    // order.
    // Returns the number of rides scheduled, or -1 if the file cannot be opened.
    public int loadRidesFromCSV(String ridesFilePath) { // O(n * (p^2 + p * h))
        if (ridesFilePath == null) // no path given
            return -1;

        Scanner input;
        try {
            input = new Scanner(new File(ridesFilePath)); // open the file
        } catch (FileNotFoundException e) {
            return -1; // file can't be opened
        }

        int count = 0; // rides scheduled so far
        while (input.hasNextLine()) {
            String line = input.nextLine();
            try {
                String[] data = line.split(",", -1); // cut the line at the commas
                if (data.length == 7) { // a ride line has 7 fields
                    String type = data[0].trim();
                    String pickupLocation = data[1].trim();
                    IDateTime start = DateTime.parse(data[2].trim()); // pickup date and time
                    IDateTime end = DateTime.parse(data[3].trim()); // dropoff date and time
                    String dropoffLocation = data[4].trim();
                    int driverId = Integer.parseInt(data[5].trim());
                    ITimeSlot slot = new TimeSlot(start, end); // throws if start >= end
                    int id = -1; // -1 = not scheduled

                    if (type.equals("PRIVATE")) {
                        int riderId = Integer.parseInt(data[6].trim());
                        id = schedulePrivateRide(pickupLocation, dropoffLocation, slot, riderId, driverId);
                    } else if (type.equals("SHARED")) {
                        String[] ids = data[6].split(";", -1); // riders are separated by ;
                        int[] riderIds = new int[ids.length];
                        for (int i = 0; i < ids.length; i++) {
                            riderIds[i] = Integer.parseInt(ids[i].trim());
                        }
                        id = scheduleSharedRide(pickupLocation, dropoffLocation, slot, riderIds, driverId);
                    }

                    if (id != -1) // count only scheduled rides
                        count++;
                }
            } catch (IllegalArgumentException e) {
                // bad line (bad number, date or time slot): skip it
            }
        }
        input.close();
        return count;
    }

    // helper methods
    // --------------------------------------------------------------------------------------------------------------------------------------------------------------------
    private <K extends Comparable<K>, T> void addToIndex(IBST<K, IBST<Integer, T>> index, K key, int id, T obj) {//O(h)
        if (index.findKey(key)) {
            IBST<Integer, T> inner = index.retrieve();
            inner.insert(id, obj);
        } else {
            IBST<Integer, T> inner = new BST<>();
            inner.insert(id, obj);
            index.insert(key, inner);
        }
    }

    // helper method removefromindex
    private <K extends Comparable<K>, T> void removeFromIndex(IBST<K, IBST<Integer, T>> index, K key, int id) {//O(h)
        if (index.findKey(key)) {
            IBST<Integer, T> inner = index.retrieve();
            inner.removeKey(id);
            if (inner.empty())
                index.removeKey(key);
        }
    }

    // deleteRide: O(p * h)
    // p = riders on the ride (1 for a private ride). Four removals are O(h) each,
    // plus one
    // removal per rider's schedule, O(h) each.
    private void deleteRide(IRide ride) {
        ridesById.removeKey(ride.getRideId());// remove from ridesbyid
        removeFromIndex(ridesByPickupLocation, ride.getPickupLocation(), ride.getRideId());// remove from pickuploc..
                                                                                           // index

        removeFromIndex(ridesByPickupTime, ride.getTimeSlot().getStart(), ride.getRideId());// remove form pickuptime
                                                                                            // index

        ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());// remove driver schedule
        if (ride instanceof IPrivateRide) {
            IPrivateRide privr = (IPrivateRide) ride;
            privr.getRider().getSchedule().removeKey(ride.getTimeSlot());
        } else if (ride instanceof ISharedRide) {
            ISharedRide sharer = (ISharedRide) ride;
            LinkedList<IRider> list = sharer.getParticipants();
            if (!list.empty()) {
                list.findFirst();
                while (!list.last()) {
                    list.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                    list.findNext();
                }
                list.retrieve().getSchedule().removeKey(ride.getTimeSlot());
            }
        }
    }

    // detachRider: O(h + p)
    // removeParticipantById on the ride's participants tree is O(p), and deleteRide
    // is O(h)
    // once the ride has no participants left.
    private void detachRider(IRide ride, int riderId) {
        if (ride instanceof IPrivateRide) {
            deleteRide(ride);
        } else if (ride instanceof ISharedRide) {
            ISharedRide sr = (ISharedRide) ride;
            sr.removeParticipantById(riderId);
            if (sr.isEmpty()) {
                deleteRide(ride);
            }
        }
    }

    // helper method to use in getAllRidesAlphabetically()
    private <T> void appendAll(LinkedList<T> aimfor, LinkedList<T> source) { // O (n)
        if (!source.empty()) {
            source.findFirst();
            while (!source.last()) {
                aimfor.insert(source.retrieve());
                source.findNext();
            }
            aimfor.insert(source.retrieve());
        }
    }

    // helper method for searchRidesByRiderName() just so i dont do loop inside loop
    private void collectRides(IBST<Integer, IRide> found, IRider rider) {// O(R*h) R=n of rides in rider schudle and h
                                                                         // is height of found
        LinkedList<IRide> rides = rider.getSchedule().inOrder();// all rides of rider
        if (!rides.empty()) {
            rides.findFirst();
            while (!rides.last()) {
                IRide r = rides.retrieve();
                found.insert(r.getRideId(), r);
                rides.findNext();
            }
            IRide r = rides.retrieve();
            found.insert(r.getRideId(), r);
        }
    }

    // rider methods
    // ----------------------------------------------------------------------------------------------------------------------
    public boolean addRider(IRider rider) {// O(h)
        if (rider == null)
            return false;

        if (ridersById.findKey(rider.getId()))// check if it already exists
            return false;

        ridersById.insert(rider.getId(), rider);
        addToIndex(ridersByName, rider.getName(), rider.getId(), rider);
        addToIndex(ridersByCity, rider.getHomeCity(), rider.getId(), rider);
        return true;
    }

    public IRider searchRiderById(int riderId) {// o(h)
        if (ridersById.findKey(riderId))
            return ridersById.retrieve();

        return null;
    }

    // Riders whose full name exactly matches, sorted by ID.
    public LinkedList<IRider> searchRidersByName(String fullName) { // O(h + k)
        if (ridersByName.findKey(fullName))
            return ridersByName.retrieve().inOrder();
        return new LinkedList<IRider>(); // .findKey() not true so give empty list, never null
    }

    // Riders from the home city, sorted by ID.
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) { // O(h + k) k is each riders inorder() on the
                                                                        // inner tree , h is findkey()
        if (ridersByCity.findKey(homeCity))
            return ridersByCity.retrieve().inOrder();
        return new LinkedList<IRider>(); // same as searchRidersByName second return
    }

    // All riders, sorted by ID.
    public LinkedList<IRider> getAllRiders() { // O(n)
        return ridersById.inOrder();
    }

    // Removes the rider: their private rides are deleted, they are removed from
    // their shared rides, and shared rides left with no riders are deleted.
    // Deleted rides are removed from every index and schedule.

    // removeRider: O(h + r * (h + p))
    // h = height of the tree r = number of rides in the rider's schedule p =
    // participants on a ride.
    // findKey, removeKey and the two removeFromIndex calls are O(h) each. inOrder()
    // on the
    // schedule is O(r). Each ride is handled by detachRider, which costs O(h + p).
    // Worst case h = n (unbalanced BST).
    public boolean removeRider(int riderId) {
        if (!ridersById.findKey(riderId)) {
            return false;
        }
        IRider rider = ridersById.retrieve();
        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while (!rides.last()) {
                detachRider(rides.retrieve(), riderId);
                rides.findNext();
            }
            detachRider(rides.retrieve(), riderId);
        }
        ridersById.removeKey(riderId);
        removeFromIndex(ridersByName, rider.getName(), riderId);
        removeFromIndex(ridersByCity, rider.getHomeCity(), riderId);
        return true;
    }

    // --------------------------------------------------------------- drivers

    // Returns false if a driver with the same ID or vehicle plate already exists.
    public boolean addDriver(IDriver driver) { // O(h)
        if (driver == null)
            return false;

        if (driversById.findKey(driver.getId()))// check if it already exists
            return false;
        if (driversByPlate.findKey(driver.getVehiclePlate()))
            return false;
        // insert
        driversById.insert(driver.getId(), driver);
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        addToIndex(driversByType, driver.getVehicleType(), driver.getId(), driver);
        return true;
    }

    // Returns null if not found.
    public IDriver searchDriverById(int driverId) {// O(h)
        if (driversById.findKey(driverId)) {
            return driversById.retrieve();
        }
        return null;
    }

    // Drivers of the vehicle type, sorted by ID. O (h + k)
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        if (driversByType.findKey(vehicleType)) {
            return driversByType.retrieve().inOrder();
        }
        return new LinkedList<IDriver>();

    }

    // All drivers, sorted by ID. O (n)
    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    // Removes the driver and deletes all their rides from every index and schedule.
    // O(h + r * p * h)
    // h = tree height, r = rides the driver has, p = riders on a ride.
    // inOrder() on the schedule is O(r), deleteRide is O(p * h) for each of the r
    // rides,
    // and the three index removals are O(h) each. Worst case h = n.
    public boolean removeDriver(int driverId) {
        if (!driversById.findKey(driverId))
            return false;
        IDriver driver = driversById.retrieve();
        LinkedList<IRide> rides = driver.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while (!rides.last()) {
                deleteRide(rides.retrieve());
                rides.findNext();
            }
            deleteRide(rides.retrieve());
        }
        driversById.removeKey(driverId);
        driversByPlate.removeKey(driver.getVehiclePlate());
        removeFromIndex(driversByType, driver.getVehicleType(), driverId);
        return true;
    }

    // ----------------------------------------------------------------- rides

    // The rider and driver must exist and the time slot must not conflict with
    // either schedule (checked with getSchedule().findKey). Returns the new ride
    // ID, or -1.
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId,
            int driverId) {// O(h)
        if (timeSlot == null || pickupLocation == null)
            return -1; // missing data
        if (!ridersById.findKey(riderId))
            return -1;// rider is not there

        IRider rider = ridersById.retrieve();// get rider

        if (!driversById.findKey(driverId))
            return -1;// driver does not exist

        IDriver driver = driversById.retrieve();// get the driver

        if (rider.getSchedule().findKey(timeSlot))
            return -1;// rider busy in that time

        if (driver.getSchedule().findKey(timeSlot))
            return -1;// same here for driver
        // everything checked now create ride,store it.
        IRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, rider, driver);
        ridesById.insert(nextRideId, ride);// index by ride id
        addToIndex(ridesByPickupLocation, pickupLocation, nextRideId, ride);// index by pick up loc
        addToIndex(ridesByPickupTime, timeSlot.getStart(), nextRideId, ride);// index by .... .. time
        rider.getSchedule().insert(timeSlot, ride);// add to rider schedule
        driver.getSchedule().insert(timeSlot, ride);// same to driver
        int id = nextRideId; // save it
        nextRideId++; // new id for next
        return id;
    }

    // Same rules for every rider; riderIds must hold at least two IDs and no
    // duplicates. If any check fails nothing changes. Returns the new ride ID, or
    // -1.
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds,
            int driverId) { // O (p^2 + p*h)
        if (timeSlot == null || pickupLocation == null || riderIds == null || riderIds.length < 2)
            return -1; // missing data

        if (!driversById.findKey(driverId))
            return -1;// driver does not exist

        IDriver driver = driversById.retrieve();// get the driver

        if (driver.getSchedule().findKey(timeSlot))
            return -1;// same here for driver

        IRider[] riders = new IRider[riderIds.length];
        for (int i = 0; i < riderIds.length; i++) {
            for (int j = 0; j < i; j++) {
                if (riderIds[j] == riderIds[i])
                    return -1;
            }
            if (!ridersById.findKey(riderIds[i]))
                return -1;// rider doesnt exist
            riders[i] = ridersById.retrieve();
            if (riders[i].getSchedule().findKey(timeSlot))
                return -1;// rider already busy in that time
        }

        // everything checked now create ride,store it.
        ISharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, driver);
        for (int i = 0; i < riders.length; i++) {
            ride.addParticipant(riders[i]);// rider join
            riders[i].getSchedule().insert(timeSlot, ride);// ride go into rider schdule
        }
        ridesById.insert(nextRideId, ride);// index by ride id
        addToIndex(ridesByPickupLocation, pickupLocation, nextRideId, ride);// index by pick up loc
        addToIndex(ridesByPickupTime, timeSlot.getStart(), nextRideId, ride);// index by .... .. time
        driver.getSchedule().insert(timeSlot, ride);// same to driver
        int id = nextRideId; // save it
        nextRideId++; // new id for next
        return id;
    }

    // Deletes the ride from every index and from the schedules of its driver and
    // riders.
    // Returns false if there is no ride with this ID.
    public boolean cancelRide(int rideId) { // O (p * h)
        if (!ridesById.findKey(rideId))
            return false;
        IRide ride = ridesById.retrieve();
        deleteRide(ride);
        return true;
    }

    // Rides from the pickup location, sorted by ride ID.
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {// O (h + k)
        if (ridesByPickupLocation.findKey(pickupLocation))
            return ridesByPickupLocation.retrieve().inOrder();
        else
            return new LinkedList<IRide>();
    }

    // Rides of any rider with this full name (found through the riders' schedules),
    // each ride once, sorted by ride ID.
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {// o (h+m+R*h2)m=n of riders with this name,
                                                                       // R=total n of rides in their schulde,h2=height
                                                                       // of tmp tree
        if (!ridersByName.findKey(riderName))
            return new LinkedList<IRide>();
        LinkedList<IRider> match = ridersByName.retrieve().inOrder();// inorder to make it a list , riders with this
                                                                     // name
        IBST<Integer, IRide> found = new BST<>();// tmp tree
        if (!match.empty()) {
            match.findFirst();
            while (!match.last()) {
                collectRides(found, match.retrieve());
                match.findNext();
            }
            collectRides(found, match.retrieve());
        }
        return found.inOrder();
    }

    // Participants of the shared ride with this ID, sorted by rider ID.
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {// O (p + h) p=n of particepents
        if (!ridesById.findKey(rideId))
            return new LinkedList<IRider>();
        IRide ride = ridesById.retrieve();
        if (ride instanceof ISharedRide) {
            ISharedRide sr = (ISharedRide) ride;
            return sr.getParticipants();
        } else
            return new LinkedList<IRider>();

    }

    // All rides, alphabetically by pickup location (ties by ride ID).
    public LinkedList<IRide> getAllRidesAlphabetically() { // O (n)
        LinkedList<IRide> result = new LinkedList<IRide>();
        LinkedList<IBST<Integer, IRide>> groups = ridesByPickupLocation.inOrder();
        if (!groups.empty()) {
            groups.findFirst();
            while (!groups.last()) {
                appendAll(result, groups.retrieve().inOrder());
                groups.findNext();
            }
            appendAll(result, groups.retrieve().inOrder());
        }
        return result;
    }

    // Rides with from <= pickup date/time <= to, sorted by pickup date/time, then
    // ride ID.
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) { // O (h + k)
        if(from==null || to ==null) return new LinkedList<IRide>();
        LinkedList<IRide> result = new LinkedList<IRide>();
        LinkedList<IBST<Integer, IRide>> groups = ridesByPickupTime.rangeSearch(from, to);
        if (!groups.empty()) {
            groups.findFirst();
            while (!groups.last()) {
                appendAll(result, groups.retrieve().inOrder());
                groups.findNext();
            }
            appendAll(result, groups.retrieve().inOrder());
        }
        return result;
    }

    // Drivers of the vehicle type with no ride overlapping the time slot, sorted by
    // ID.
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {// O(h + d * h)
                                                                                                  // d=driver of
                                                                                                  // selected
                                                                                                  // type,h=tree hight
        if (!driversByType.findKey(vehicleType))
            return new LinkedList<IDriver>();
        LinkedList<IDriver> drivers = driversByType.retrieve().inOrder();
        LinkedList<IDriver> result = new LinkedList<IDriver>();
        drivers.findFirst();
        while (!drivers.last()) {
            IDriver d = drivers.retrieve(); // cuurent driver
            if (!d.getSchedule().findKey(timeSlot)) {// no ride overlap = available
                result.insert(d);
            }
            drivers.findNext();
        }
        IDriver d = drivers.retrieve(); // last driver
        if (!d.getSchedule().findKey(timeSlot))
            result.insert(d);
        return result;
    }

    // ------------------------------------------------------- tree statistics

    // Number of nodes visited when the rider-ID index is searched for this ID
    // (IBST.nbKeyComp).
    public int nbKeyCompRiderById(int riderId) { // O (h)
        return ridersById.nbKeyComp(riderId);
    }

    // size() of the given index; for a BST inside a BST, the number of keys of the outer BST.
    public int indexSize(IndexName index) { // O (1)
        switch (index) {
            case RIDERS_BY_ID: // same names from IndexName.java
                return ridersById.size();
            case RIDERS_BY_NAME:
                return ridersByName.size();
            case RIDERS_BY_HOME_CITY:
                return ridersByCity.size();
            case DRIVERS_BY_ID:
                return driversById.size();
            case DRIVERS_BY_PLATE:
                return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByType.size();
            case RIDES_BY_ID:
                return ridesById.size();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.size();
            default:
                return 0;
        }
    }

    public int indexHeight(IndexName index) {// O (n)
        switch (index) {
            case RIDERS_BY_ID: // same name from IndexName.java
                return ridersById.height();
            case RIDERS_BY_NAME:
                return ridersByName.height();
            case RIDERS_BY_HOME_CITY:
                return ridersByCity.height();
            case DRIVERS_BY_ID:
                return driversById.height();
            case DRIVERS_BY_PLATE:
                return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByType.height();
            case RIDES_BY_ID:
                return ridesById.height();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.height();
            default:
                return 0;
        }
    }
}