//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.service;

import part1.data.RoomRepository;
import part1.model.Room;
import part1.pattern.RoomFactory;

import java.util.List;
import java.util.Objects;

public class RoomService {

    private final RoomRepository repository;
    private final RoomFactory factory;

    public RoomService(
            RoomRepository repository,
            RoomFactory factory
    ) {
        this.repository = Objects.requireNonNull(
                repository,
                "RoomRepository cannot be null"
        );

        this.factory = Objects.requireNonNull(
                factory,
                "RoomFactory cannot be null"
        );
    }

    public Room register(
            String name,
            String difficulty,
            double price
    ) {

        validateRoomInformation(name, difficulty, price);

        Room room = factory.create(
                name,
                difficulty,
                price
        );

        return repository.save(room);
    }

    public List<Room> all() {
        return repository.findAll();
    }

    private void validateRoomInformation(
            String name,
            String difficulty,
            double price
    ) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Room name cannot be empty"
            );
        }

        if (difficulty == null || difficulty.isBlank()) {
            throw new IllegalArgumentException(
                    "Room difficulty cannot be empty"
            );
        }

        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException(
                    "Room price must be a positive number"
            );
        }
    }
}
