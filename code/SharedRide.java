//Walid Halabi 446109612

public class SharedRide extends Ride implements ISharedRide
{
    public SharedRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver)
    {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        // TODO
    }

    public boolean hasRider(int riderId)
    {
        // TODO
        return false;
    }

    public LinkedList<IRider> getParticipants()
    {
        // TODO
        return null;
    }

    public boolean addParticipant(IRider rider)
    {
        // TODO
        return false;
    }

    public boolean removeParticipantById(int riderId)
    {
        // TODO
        return false;
    }

    public boolean isEmpty()
    {
        // TODO
        return false;
    }
}
