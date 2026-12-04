
// Student Name: Nawaf turki alqusair
// Student Number: 446107045

public class Driver extends Person implements IDriver {

    private final String vehiclePlate;
    private final VehicleType vehicleType;

    // O(1)
    public Driver(int id, String name, String phoneNumber,
                  String vehiclePlate, VehicleType vehicleType) {

        super(id, name, phoneNumber);

        if (vehiclePlate == null || vehiclePlate.length() != 7)
            throw new IllegalArgumentException("Invalid vehicle plate");

        // Validate the first three uppercase letters
        for (int i = 0; i < 3; i++) {
            if (vehiclePlate.charAt(i) < 'A' ||
                vehiclePlate.charAt(i) > 'Z')
                throw new IllegalArgumentException("Invalid vehicle plate");
        }

        // Validate the last four digits
        for (int i = 3; i < 7; i++) {
            if (vehiclePlate.charAt(i) < '0' ||
                vehiclePlate.charAt(i) > '9')
                throw new IllegalArgumentException("Invalid vehicle plate");
        }

        if (vehicleType == null)
            throw new IllegalArgumentException("Invalid vehicle type");

        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

    // O(1)
    @Override
    public String getVehiclePlate() {
        return vehiclePlate;
    }

    // O(1)
    @Override
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    // O(1)
    @Override
    public int compareTo(IDriver other) {
        if (getId() > other.getId())
            return 1;
        else if (getId() < other.getId())
            return -1;
        else
            return 0;
    }

    // O(1)
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof IDriver))
            return false;

        IDriver other = (IDriver) obj;

        return getId() == other.getId();
    }

    // O(1)
    @Override
    public int hashCode() {
        return getId();
    }

    // O(1) assuming bounded name length
    @Override
    public String toString() {
        return super.toString() +
               ", Vehicle Plate: " + vehiclePlate +
               ", Vehicle Type: " + vehicleType;
    }
}
