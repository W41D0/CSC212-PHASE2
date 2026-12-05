//Walid Halabi 446109612

public class SharedRide extends Ride implements ISharedRide
{
    private final IBST<Integer, IRider> participants;

    public SharedRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver)//O(1)
    {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.participants = new BST<Integer, IRider>();
    }

    public boolean hasRider(int riderId)//O(h) (h = height)
    {
        return participants.findKey(riderId);
    }

    public LinkedList<IRider> getParticipants()//O(p) (p = participants)
    {
        return participants.inOrder();
    }

    public boolean addParticipant(IRider rider)//O(h) (h = height)
    {
        return participants.insert(rider.getId(), rider);
    }

    public boolean removeParticipantById(int riderId)//O(h) (h = height)
    {
        return participants.removeKey(riderId);
    }

    public boolean isEmpty()//O(1)
    {
        return participants.empty();
    }
}
