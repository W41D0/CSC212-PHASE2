//Walid Halabi 446109612

public class PrivateRide extends Ride implements IPrivateRide
{
    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IRider rider, IDriver driver)
    {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        // TODO
    }

    public IRider getRider()
    {
        // TODO
        return null;
    }

    public boolean hasRider(int riderId)
    {
        // TODO
        return false;
    }
}
