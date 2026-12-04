//Walid Halabi 446109612

public abstract class Ride implements IRide
{
    protected final int rideId;
    protected final String pickupLocation;
    protected final String dropoffLocation;
    protected final ITimeSlot timeSlot;
    protected final IDriver driver;

    public Ride(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver)//O(1)
    {
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    public int getRideId()//O(1)
    {
        return rideId;
    }

    public String getPickupLocation()//O(1)
    {
        return pickupLocation;
    }

    public String getDropoffLocation()//O(1)
    {
        return dropoffLocation;
    }

    public ITimeSlot getTimeSlot()//O(1)
    {
        return timeSlot;
    }

    public IDriver getDriver()//O(1)
    {
        return driver;
    }

    public abstract boolean hasRider(int riderId);

    @Override
    public String toString()//O(1)
    {
        return "Ride ID: " + rideId + "\nPickup Location: " + pickupLocation + "\nDropOff Location: " + dropoffLocation + "\nPickup Time: " + timeSlot.getStart() + "\nDropOff Time: " + timeSlot.getEnd() + "\nDriver: " + driver;
    }

    @Override
    public int compareTo(IRide other)//O(1)
    {
        int compare = getRideId() - other.getRideId();
        return compare;
    }
}
