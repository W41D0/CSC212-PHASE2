//Walid Halabi 446109612

public class PrivateRide extends Ride implements IPrivateRide
{
    private final IRider rider;

    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IRider rider, IDriver driver)//O(1)
    {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.rider = rider;
    }

    public IRider getRider()//O(1)
    {
        return rider;
    }

    public boolean hasRider(int riderId)//O(1)
    {
        return riderId == rider.getId();
    }
}
