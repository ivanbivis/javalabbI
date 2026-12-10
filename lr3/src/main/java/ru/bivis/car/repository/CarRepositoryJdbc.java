package ru.bivis.car.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.bivis.car.entity.CarEntity;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarRepositoryJdbc implements CarRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(CarRepositoryJdbc.class);

    private static final String INSERT = "INSERT INTO car (model, year) VALUES (?, ?)";
    private static final String SELECT_BY_ID = "SELECT id, model, year FROM car WHERE id = ?";
    private static final String SELECT_BY_MODEL = "SELECT id, model, year FROM car WHERE model = ?";
    private static final String SELECT_ALL = "SELECT id, model, year FROM car ORDER BY id";
    private static final String UPDATE = "UPDATE car SET model = ?, year = ? WHERE id = ?";
    private static final String DELETE_BY_ID = "DELETE FROM car WHERE id = ?";

    private final DataSource dataSource;

    public CarRepositoryJdbc(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public int save(CarEntity car) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, car.getModel());
            statement.setInt(2, car.getYear());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    String message = "Не удалось получить id созданной записи " + car;
                    LOGGER.error(message);
                    throw new RepositoryException(message);
                }
                int id = keys.getInt(1);
                car.setId(id);
                return id;
            }
        } catch (SQLException e) {
            throw error("Ошибка при сохранении " + car, e);
        }
    }

    @Override
    public Optional<CarEntity> findById(int id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setInt(1, id);
            return querySingle(statement);
        } catch (SQLException e) {
            throw error("Ошибка при поиске по id=" + id, e);
        }
    }

    @Override
    public Optional<CarEntity> findByField(String model) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_MODEL)) {
            statement.setString(1, model);
            return querySingle(statement);
        } catch (SQLException e) {
            throw error("Ошибка при поиске по model=" + model, e);
        }
    }

    @Override
    public List<CarEntity> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            List<CarEntity> result = new ArrayList<>();
            while (resultSet.next()) {
                result.add(map(resultSet));
            }
            return result;
        } catch (SQLException e) {
            throw error("Ошибка при получении всех записей", e);
        }
    }

    @Override
    public boolean update(CarEntity car) {
        if (car.getId() == null) {
            return false;
        }
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            statement.setString(1, car.getModel());
            statement.setInt(2, car.getYear());
            statement.setInt(3, car.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw error("Ошибка при обновлении " + car, e);
        }
    }

    @Override
    public void deleteById(int id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_BY_ID)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw error("Ошибка при удалении id=" + id, e);
        }
    }

    private RepositoryException error(String message, SQLException e) {
        LOGGER.error(message, e);
        return new RepositoryException(message, e);
    }

    private Optional<CarEntity> querySingle(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
        }
    }

    private CarEntity map(ResultSet resultSet) throws SQLException {
        return new CarEntity(resultSet.getInt("id"), resultSet.getString("model"), resultSet.getInt("year"));
    }
}
