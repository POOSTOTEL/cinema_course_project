package org.openjfx.api;

import com.fasterxml.jackson.core.type.TypeReference;
import org.openjfx.api.exception.ApiException;
import org.openjfx.dto.*;
import org.openjfx.dto.common.ApiResponse;
import org.openjfx.dto.request.*;
import org.openjfx.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * CinemaApiService - высокоуровневый сервис для работы с REST API кинотеатра
 * 
 * Обертка над ApiClient для удобного вызова всех эндпоинтов сервера:
 * - Авторизация (login, logout)
 * - Управление пользователями (CRUD)
 * - Управление фильмами (CRUD)
 * - Управление залами (CRUD)
 * - Управление сеансами (CRUD, статусы)
 * - Управление билетами (создание, обновление статуса)
 * 
 * Использует Session-based аутентификацию (cookies - JSESSIONID)
 * Преобразует DTO в Model объекты для использования в UI
 */
public class CinemaApiService {
    private final ApiClient apiClient;

    public CinemaApiService() {
        this.apiClient = new ApiClient();
    }

    /**
     * Выход из системы - удаляет сессию на сервере и очищает cookies
     * Никогда не бросает исключений - всегда очищает cookies локально
     */
    public void logout() {
        try {
            // Вызываем эндпоинт logout на сервере
            apiClient.post("/api/auth/logout", new Object());
            // Не проверяем ответ, т.к. даже если сессия уже истекла, нужно очистить cookies
        } catch (Exception e) {
            // Игнорируем ошибки, главное - очистить cookies
        } finally {
            // Всегда очищаем cookies локально
            apiClient.clearCookies();
        }
    }

    // ==================== Авторизация ====================

    /**
     * Аутентифицировать пользователя
     * Создаёт сессию на сервере (JSESSIONID cookie сохраняется автоматически)
     */
    public User login(String username, String password) throws ApiException {
        return executeApiCall(() -> {
            LoginRequest loginRequest = new LoginRequest(username, password);
            ApiClient.ApiResponse response = apiClient.post("/api/auth/login", loginRequest);

            apiClient.checkResponse(response, "/api/auth/login", "Ошибка аутентификации");

            // Теперь сервер возвращает UserDto напрямую без ApiResponse wrapper
            UserDto userDto = apiClient.parseResponse(response.getBody(), UserDto.class);

            // Сессия создана на сервере, JSESSIONID cookie сохранён автоматически
            // Больше не нужно setAuth - используем cookies

            return convertUserDtoToModel(userDto);
        }, "аутентификации");
    }

    // ==================== Регистрация ====================

    /**
     * Зарегистрировать нового клиента
     */
    public User register(String username, String password, String fullName, String email, String phone) throws ApiException {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("username", username);
            request.put("password", password);
            request.put("fullName", fullName);
            request.put("email", email);
            request.put("phone", phone);

            ApiClient.ApiResponse response = apiClient.post("/api/auth/register", request);
            apiClient.checkResponse(response, "/api/auth/register", "Ошибка регистрации");

            UserDto userDto = apiClient.parseResponse(response.getBody(), UserDto.class);
            return convertUserDtoToModel(userDto);
        }, "регистрации");
    }

    // ==================== Мои билеты (CLIENT) ====================

    /**
     * Получить билеты текущего клиента
     */
    public List<Ticket> getMyTickets() throws Exception {
        return executeApiCall(() -> {
            String endpoint = "/api/tickets/my";
            ApiClient.ApiResponse response = apiClient.get(endpoint);
            apiClient.checkResponse(response, endpoint, "Не удалось загрузить мои билеты");

            TicketDto[] dtos = apiClient.parseResponse(response.getBody(), TicketDto[].class);
            return java.util.Arrays.stream(dtos)
                    .map(this::convertTicketDtoToModel)
                    .collect(java.util.stream.Collectors.toList());
        }, "загрузки билетов");
    }

    // ==================== Аналитика ====================

    /**
     * Дашборд администратора
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getAdminDashboard(String from, String to) throws Exception {
        String endpoint = "/api/analytics/admin/dashboard";
        String params = "";
        if (from != null) params += "?from=" + from;
        if (to != null) params += (params.isEmpty() ? "?" : "&") + "to=" + to;

        ApiClient.ApiResponse response = apiClient.get(endpoint + params);
        apiClient.checkResponse(response, endpoint, "Не удалось загрузить аналитику");

        return apiClient.parseResponse(response.getBody(), new TypeReference<Map<String, Object>>() {});
    }

    /**
     * Статистика кассира за смену
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getCashierShiftStats() throws Exception {
        String endpoint = "/api/analytics/cashier/shift";
        ApiClient.ApiResponse response = apiClient.get(endpoint);
        apiClient.checkResponse(response, endpoint, "Не удалось загрузить статистику");

        return apiClient.parseResponse(response.getBody(), new TypeReference<Map<String, Object>>() {});
    }

    /**
     * Персональная статистика клиента
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getClientStats() throws Exception {
        String endpoint = "/api/analytics/client/stats";
        ApiClient.ApiResponse response = apiClient.get(endpoint);
        apiClient.checkResponse(response, endpoint, "Не удалось загрузить статистику");

        return apiClient.parseResponse(response.getBody(), new TypeReference<Map<String, Object>>() {});
    }

    // ==================== Получение фильмов ====================

    /**
     * Получить все фильмы
     */
    public List<Movie> getAllMovies() throws Exception {
        ApiClient.ApiResponse response = apiClient.get("/api/movies");
        apiClient.checkResponse(response, "/api/movies", "Не удалось загрузить фильмы");

        // Сервер возвращает List<MovieDto> напрямую
        List<MovieDto> movieDtos = apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<MovieDto>>() {
                });

        return movieDtos.stream()
                .map(this::convertMovieDtoToModel)
                .collect(Collectors.toList());
    }

    // ==================== Получение залов ====================

    /**
     * Получить все залы
     */
    public List<Hall> getAllHalls() throws Exception {
        ApiClient.ApiResponse response = apiClient.get("/api/halls");
        apiClient.checkResponse(response, "/api/halls", "Не удалось загрузить залы");

        List<HallDto> hallDtos = apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<HallDto>>() {
                });

        return hallDtos.stream()
                .map(this::convertHallDtoToModel)
                .collect(Collectors.toList());
    }

    // ==================== Залы по фильму ====================

    /**
     * Получить залы для конкретного фильма
     */
    public List<Hall> getHallsForMovie(UUID movieId) throws Exception {
        ApiClient.ApiResponse response = apiClient.get("/api/halls?movieId=" + movieId);
        apiClient.checkResponse(response, "/api/halls", "Не удалось загрузить залы");

        List<HallDto> hallDtos = apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<HallDto>>() {
                });

        return hallDtos.stream()
                .map(this::convertHallDtoToModel)
                .collect(Collectors.toList());
    }

    // ==================== Получение расписания ====================

    /**
     * Получить расписание зала на дату
     */
    public List<Session> getHallScheduleForDate(UUID hallId, LocalDate date) throws Exception {
        String endpoint = "/api/schedule/daily/" + date.toString() + "?hallId=" + hallId;
        ApiClient.ApiResponse response = apiClient.get(endpoint);

        apiClient.checkResponse(response, endpoint, "Не удалось получить расписание зала");

        List<SessionDto> sessionDtos = apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<SessionDto>>() {
                });

        return sessionDtos.stream()
                .map(this::convertSessionDtoToModel)
                .collect(Collectors.toList());
    }

    // ==================== Получение доступных слотов ====================

    /**
     * Получить доступные временные слоты для создания сеанса
     */
    public List<LocalTime> getAvailableTimeSlots(UUID hallId, UUID movieId, LocalDate date) throws Exception {
        String endpoint = String.format("/api/sessions/available-slots?hallId=%s&movieId=%s&date=%s",
                hallId, movieId, date.toString());

        ApiClient.ApiResponse response = apiClient.get(endpoint);

        apiClient.checkResponse(response, endpoint, "Не удалось получить доступные слоты");

        return apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<LocalTime>>() {
                });
    }

    // ==================== Создание сеанса ====================

    /**
     * Создать сеанс
     */
    public Session createSession(UUID hallId, UUID movieId, String clientName,
            String clientPhone, LocalDateTime startTime) throws ApiException {
        return executeApiCall(() -> {
            CreateSessionRequest sessionRequest = new CreateSessionRequest();
            sessionRequest.setHallId(hallId);
            sessionRequest.setMovieId(movieId);
            sessionRequest.setClientName(clientName);
            sessionRequest.setClientPhone(clientPhone);
            sessionRequest.setDate(startTime.toLocalDate());
            sessionRequest.setTime(startTime.toLocalTime());

            ApiClient.ApiResponse response = apiClient.post("/api/sessions", sessionRequest);
            apiClient.checkResponse(response, "/api/sessions", "Не удалось создать сеанс");

            SessionDto sessionDto = apiClient.parseResponse(response.getBody(), SessionDto.class);

            return convertSessionDtoToModel(sessionDto);
        }, "создания записи");
    }

    // ==================== Работа с записями ====================

    /**
     * Получить все сеансы (без фильтрации)
     */
    public List<Session> getAllSessions() throws Exception {
        String endpoint = "/api/sessions";
        ApiClient.ApiResponse response = apiClient.get(endpoint);

        apiClient.checkResponse(response, endpoint, "Не удалось получить список сеансов");

        List<SessionDto> sessionDtos = apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<SessionDto>>() {
                });

        return sessionDtos.stream()
                .map(this::convertSessionDtoToModel)
                .collect(Collectors.toList());
    }

    /**
     * Получить все записи на определенную дату
     */
    public List<Session> getDailySchedule(LocalDate date) throws Exception {
        String endpoint = "/api/schedule/daily/" + date.toString();
        ApiClient.ApiResponse response = apiClient.get(endpoint);

        apiClient.checkResponse(response, endpoint, "Не удалось получить расписание на дату");

        List<SessionDto> sessionDtos = apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<SessionDto>>() {
                });

        return sessionDtos.stream()
                .map(this::convertSessionDtoToModel)
                .collect(Collectors.toList());
    }

    /**
     * Получить расписание зала на дату
     */
    public List<Session> getHallSchedule(UUID hallId, LocalDate date) throws Exception {
        return getHallScheduleForDate(hallId, date);
    }

    /**
     * Обновить сеанс
     */
    public void updateSession(UUID sessionId, UUID hallId, UUID movieId,
            LocalDate date, java.time.LocalTime time, String clientName, String clientPhone, String clientEmail)
            throws Exception {
        CreateSessionRequest request = new CreateSessionRequest();
        request.setHallId(hallId);
        request.setMovieId(movieId);
        request.setDate(date);
        request.setTime(time);
        request.setClientName(clientName);
        request.setClientPhone(clientPhone);
        request.setClientEmail(clientEmail);

        String endpoint = "/api/sessions/" + sessionId;
        ApiClient.ApiResponse response = apiClient.put(endpoint, request);

        apiClient.checkResponse(response, endpoint, "Не удалось обновить сеанс");
    }

    /**
     * Удалить сеанс
     */
    public void deleteSession(UUID sessionId) throws Exception {
        String endpoint = "/api/sessions/" + sessionId;
        ApiClient.ApiResponse response = apiClient.delete(endpoint);

        apiClient.checkResponse(response, endpoint, "Не удалось удалить сеанс");
    }

    // ==================== Управление фильмами ====================

    /**
     * Создать фильм
     */
    public Movie createMovie(String title, int duration) throws ApiException {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("title", title);
            request.put("duration", duration);

            ApiClient.ApiResponse response = apiClient.post("/api/movies", request);
            apiClient.checkResponse(response, "/api/movies", "Не удалось создать фильм");

            MovieDto movieDto = apiClient.parseResponse(response.getBody(), MovieDto.class);

            return convertMovieDtoToModel(movieDto);
        }, "создания фильма");
    }

    /**
     * Обновить фильм
     */
    public Movie updateMovie(UUID movieId, String title, int duration) throws ApiException {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("title", title);
            request.put("duration", duration);

            ApiClient.ApiResponse response = apiClient.put("/api/movies/" + movieId, request);
            apiClient.checkResponse(response, "/api/movies/" + movieId, "Не удалось обновить фильм");

            // Возвращаем обновленный фильм
            MovieDto movieDto = apiClient.parseResponse(response.getBody(), MovieDto.class);

            return convertMovieDtoToModel(movieDto);
        }, "обновления фильма");
    }

    /**
     * Удалить фильм
     */
    public void deleteMovie(UUID movieId) throws Exception {
        ApiClient.ApiResponse response = apiClient.delete("/api/movies/" + movieId);
        apiClient.checkResponse(response, "/api/movies/" + movieId, "Не удалось удалить фильм");
    }

    // ==================== Управление пользователями ====================

    /**
     * Получить всех пользователей (для админа)
     */
    public List<User> getAllUsers() throws Exception {
        ApiClient.ApiResponse response = apiClient.get("/api/users");
        apiClient.checkResponse(response, "/api/users", "Не удалось загрузить пользователей");

        List<UserDto> userDtos = apiClient.parseResponse(
                response.getBody(),
                new TypeReference<List<UserDto>>() {
                });

        return userDtos.stream()
                .map(this::convertUserDtoToModel)
                .collect(Collectors.toList());
    }

    /**
     * Создать пользователя
     */
    public User createUser(String username, String password, String role, String fullName,
            String email, String phone) throws Exception {
        return createUser(username, password, role, fullName, email, phone, null, null);
    }

    /**
     * Создать пользователя
     */
    public User createUser(String username, String password, String role, String fullName,
            String email, String phone, String specialization, List<UUID> movieIds) throws ApiException {
        return executeApiCall(() -> {
            CreateUserRequest request = new CreateUserRequest();
            request.setUsername(username);
            request.setPassword(password);
            request.setRole(role);
            request.setFullName(fullName);
            request.setEmail(email);
            request.setPhone(phone);
            request.setSpecialization(specialization);
            request.setMovieIds(movieIds);

            ApiClient.ApiResponse response = apiClient.post("/api/users", request);
            apiClient.checkResponse(response, "/api/users", "Не удалось создать пользователя");

            UserDto userDto = apiClient.parseResponse(response.getBody(), UserDto.class);

            return convertUserDtoToModel(userDto);
        }, "создания пользователя");
    }

    /**
     * Обновить пользователя
     */
    public User updateUser(UUID userId, String fullName, String email, String phone) throws Exception {
        return updateUser(userId, fullName, email, phone, null, null);
    }

    /**
     * Обновить пользователя
     */
    public User updateUser(UUID userId, String fullName, String email, String phone,
            String specialization, List<UUID> movieIds) throws ApiException {
        return executeApiCall(() -> {
            UpdateUserRequest request = new UpdateUserRequest();
            request.setFullName(fullName);
            request.setEmail(email);
            request.setPhone(phone);
            request.setSpecialization(specialization);
            request.setMovieIds(movieIds);

            ApiClient.ApiResponse response = apiClient.put("/api/users/" + userId, request);
            apiClient.checkResponse(response, "/api/users/" + userId, "Не удалось обновить пользователя");

            // Возвращаем обновленного пользователя
            UserDto userDto = apiClient.parseResponse(response.getBody(), UserDto.class);

            return convertUserDtoToModel(userDto);
        }, "обновления пользователя");
    }

    /**
     * Изменить пароль пользователя
     */
    public void changeUserPassword(UUID userId, String newPassword) throws ApiException {
        executeApiCall(() -> {
            ResetPasswordRequest request = new ResetPasswordRequest(newPassword);

            ApiClient.ApiResponse response = apiClient.put("/api/users/" + userId + "/password", request);
            apiClient.checkResponse(response, "/api/users/" + userId + "/password", "Не удалось изменить пароль");

            return null; // void method
        }, "изменения пароля");
    }

    /**
     * Удалить пользователя
     */
    public void deleteUser(UUID userId) throws Exception {
        ApiClient.ApiResponse response = apiClient.delete("/api/users/" + userId);
        apiClient.checkResponse(response, "/api/users/" + userId, "Не удалось удалить пользователя");
    }

    // ==================== Универсальные обертки для API вызовов
    // ====================

    /**
     * Универсальная обертка для API вызовов с автоматической обработкой ошибок
     */
    @FunctionalInterface
    private interface ApiCall<T> {
        T execute() throws Exception;
    }

    /**
     * Выполняет API вызов с элегантной обработкой ошибок
     */
    private <T> T executeApiCall(ApiCall<T> apiCall, String operationName) throws ApiException {
        try {
            return apiCall.execute();
        } catch (ApiException e) {
            throw e; // Пробрасываем ApiException как есть с полной информацией
        } catch (Exception e) {
            // Для других исключений создаем простое сообщение без дублирования контекста
            throw new ApiException(e.getMessage() != null ? e.getMessage() : "Ошибка " + operationName);
        }
    }

    // ==================== Конвертация DTO -> Model ====================

    /**
     * Конвертирует UserDto в модель User
     */
    private User convertUserDtoToModel(UserDto dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        user.setFullName(dto.getFullName());
        user.setActive(dto.isActive());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());

        // Преобразуем dto.Role в model.Role
        if (dto.getRole() != null) {
            try {
                user.setRole(org.openjfx.model.Role.valueOf(dto.getRole().toString()));
            } catch (IllegalArgumentException e) {
                // Если роль неизвестна, устанавливаем null
                user.setRole(null);
            }
        }

        return user;
    }

    /**
     * Конвертирует MovieDto в модель Movie
     */
    private Movie convertMovieDtoToModel(MovieDto dto) {
        Movie movie = new Movie();
        movie.setId(dto.getId());
        movie.setTitle(dto.getTitle());
        movie.setDuration(dto.getDuration());
        return movie;
    }

    /**
     * Конвертирует SimpleMovieDto в модель Movie
     */
    private Movie convertSimpleMovieDtoToModel(SimpleMovieDto dto) {
        Movie movie = new Movie();
        movie.setId(dto.getId());
        movie.setTitle(dto.getTitle());
        movie.setDuration(dto.getDuration());
        return movie;
    }

    /**
     * Конвертирует HallDto в модель Hall
     */
    private Hall convertHallDtoToModel(HallDto dto) {
        Hall hall = new Hall();
        hall.setId(dto.getId());
        hall.setName(dto.getName());
        hall.setRows(dto.getRows());
        hall.setSeatsPerRow(dto.getSeatsPerRow());
        hall.setTotalSeats(dto.getTotalSeats());
        return hall;
    }

    /**
     * Конвертирует SimpleHallDto в модель Hall
     */
    private Hall convertSimpleHallDtoToModel(SimpleHallDto dto) {
        Hall hall = new Hall();
        hall.setId(dto.getId());
        hall.setName(dto.getName());
        return hall;
    }

    /**
     * Конвертирует SessionDto в модель Session
     */
    private Session convertSessionDtoToModel(SessionDto dto) {
        Session session = new Session();
        session.setId(dto.getId());
        session.setStartTime(dto.getStartTime());
        session.setEndTime(dto.getEndTime());
        session.setTicketPrice(dto.getTicketPrice());

        // Преобразуем связанные объекты
        if (dto.getHall() != null) {
            session.setHall(convertHallDtoToModel(dto.getHall()));
        }

        if (dto.getMovie() != null) {
            session.setMovie(convertSimpleMovieDtoToModel(dto.getMovie()));
        }

        return session;
    }

    // ==================== Управление залами ====================

    public Hall createHall(String name, int rows, int seatsPerRow) throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("name", name);
            request.put("rows", rows);
            request.put("seatsPerRow", seatsPerRow);

            ApiClient.ApiResponse response = apiClient.post("/api/halls", request);
            apiClient.checkResponse(response, "/api/halls", "Не удалось создать зал");

            HallDto dto = apiClient.parseResponse(response.getBody(), HallDto.class);
            return convertHallDtoToModel(dto);
        }, "создания зала");
    }

    public Hall updateHall(UUID id, String name, int rows, int seatsPerRow) throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("name", name);
            request.put("rows", rows);
            request.put("seatsPerRow", seatsPerRow);

            ApiClient.ApiResponse response = apiClient.put("/api/halls/" + id, request);
            apiClient.checkResponse(response, "/api/halls/" + id, "Не удалось обновить зал");

            HallDto dto = apiClient.parseResponse(response.getBody(), HallDto.class);
            return convertHallDtoToModel(dto);
        }, "обновления зала");
    }

    public void deleteHall(UUID id) throws Exception {
        executeApiCall(() -> {
            ApiClient.ApiResponse response = apiClient.delete("/api/halls/" + id);
            apiClient.checkResponse(response, "/api/halls/" + id, "Не удалось удалить зал");

            return null;
        }, "удаления зала");
    }

    // ===== SESSIONS =====

    public org.openjfx.model.Session createSession(UUID hallId, UUID movieId, LocalDateTime startTime,
            BigDecimal ticketPrice) throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("hallId", hallId.toString());
            request.put("movieId", movieId.toString());
            request.put("startTime", startTime.toString());
            request.put("ticketPrice", ticketPrice);

            ApiClient.ApiResponse response = apiClient.post("/api/sessions", request);
            apiClient.checkResponse(response, "/api/sessions", "Не удалось создать сеанс");

            SessionDto dto = apiClient.parseResponse(response.getBody(), SessionDto.class);
            return convertSessionDtoToModel(dto);
        }, "создания сеанса");
    }

    public org.openjfx.model.Session updateSession(UUID id, UUID hallId, UUID movieId, LocalDateTime startTime,
            BigDecimal ticketPrice) throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("hallId", hallId.toString());
            request.put("movieId", movieId.toString());
            request.put("startTime", startTime.toString());
            request.put("ticketPrice", ticketPrice);

            ApiClient.ApiResponse response = apiClient.put("/api/sessions/" + id, request);
            apiClient.checkResponse(response, "/api/sessions/" + id, "Не удалось обновить сеанс");

            SessionDto dto = apiClient.parseResponse(response.getBody(), SessionDto.class);
            return convertSessionDtoToModel(dto);
        }, "обновления сеанса");
    }

    // ===== TICKETS =====

    /**
     * Получить список зарегистрированных клиентов (для ADMIN/CASHIER)
     */
    public List<User> getClients(String search) throws Exception {
        return executeApiCall(() -> {
            String endpoint = "/api/users/clients";
            if (search != null && !search.isBlank()) {
                endpoint += "?search=" + java.net.URLEncoder.encode(search, java.nio.charset.StandardCharsets.UTF_8);
            }
            ApiClient.ApiResponse response = apiClient.get(endpoint);
            apiClient.checkResponse(response, endpoint, "Не удалось загрузить клиентов");

            List<UserDto> dtos = apiClient.parseResponse(
                    response.getBody(),
                    new TypeReference<List<UserDto>>() {});
            return dtos.stream()
                    .map(this::convertUserDtoToModel)
                    .collect(Collectors.toList());
        }, "загрузки клиентов");
    }

    public List<Ticket> getTicketsBySession(UUID sessionId) throws Exception {
        return executeApiCall(() -> {
            String endpoint = "/api/tickets/session/" + sessionId;
            ApiClient.ApiResponse response = apiClient.get(endpoint);

            apiClient.checkResponse(response, endpoint, "Не удалось получить билеты сеанса");

            List<TicketDto> dtos = apiClient.parseResponse(
                    response.getBody(),
                    new TypeReference<List<TicketDto>>() {
                    });

            return dtos.stream()
                    .map(this::convertTicketDtoToModel)
                    .collect(Collectors.toList());
        }, "получения билетов");
    }

    public Ticket createTicket(UUID sessionId, UUID clientUserId, int seatRow, int seatNumber)
            throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("sessionId", sessionId.toString());
            request.put("clientUserId", clientUserId.toString());
            request.put("seatRow", seatRow);
            request.put("seatNumber", seatNumber);

            String endpoint = "/api/tickets";
            ApiClient.ApiResponse response = apiClient.post(endpoint, request);

            apiClient.checkResponse(response, endpoint, "Не удалось создать билет");

            TicketDto dto = apiClient.parseResponse(
                    response.getBody(),
                    TicketDto.class);

            return convertTicketDtoToModel(dto);
        }, "создания билета");
    }

    public Ticket createTicketWithStatus(UUID sessionId, UUID clientUserId, int seatRow, int seatNumber,
            TicketStatus status) throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("sessionId", sessionId.toString());
            request.put("clientUserId", clientUserId.toString());
            request.put("seatRow", seatRow);
            request.put("seatNumber", seatNumber);
            request.put("status", status.toString());

            String endpoint = "/api/tickets";
            ApiClient.ApiResponse response = apiClient.post(endpoint, request);

            apiClient.checkResponse(response, endpoint, "Не удалось создать билет");

            TicketDto dto = apiClient.parseResponse(
                    response.getBody(),
                    TicketDto.class);

            return convertTicketDtoToModel(dto);
        }, "создания билета");
    }

    /**
     * Оплатить билет через платёжную систему (CLIENT)
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> payTicket(UUID ticketId, String cardLastFour) throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("cardLastFour", cardLastFour);

            String endpoint = "/api/tickets/" + ticketId + "/pay";
            ApiClient.ApiResponse response = apiClient.post(endpoint, request);
            apiClient.checkResponse(response, endpoint, "Ошибка оплаты");

            return apiClient.parseResponse(response.getBody(), new TypeReference<Map<String, Object>>() {});
        }, "оплаты билета");
    }

    public Ticket updateTicketStatus(UUID id, TicketStatus newStatus) throws Exception {
        return executeApiCall(() -> {
            Map<String, Object> request = new HashMap<>();
            request.put("status", newStatus.toString());

            String endpoint = "/api/tickets/" + id + "/status";
            ApiClient.ApiResponse response = apiClient.put(endpoint, request);

            apiClient.checkResponse(response, endpoint, "Не удалось обновить статус билета");

            TicketDto dto = apiClient.parseResponse(
                    response.getBody(),
                    TicketDto.class);

            return convertTicketDtoToModel(dto);
        }, "обновления статуса билета");
    }

    /**
     * Получить все билеты (для ADMIN, CASHIER)
     */
    public List<Ticket> getAllTickets() throws Exception {
        return executeApiCall(() -> {
            String endpoint = "/api/tickets";
            ApiClient.ApiResponse response = apiClient.get(endpoint);

            apiClient.checkResponse(response, endpoint, "Не удалось загрузить билеты");

            TicketDto[] dtos = apiClient.parseResponse(response.getBody(), TicketDto[].class);

            return java.util.Arrays.stream(dtos)
                    .map(this::convertTicketDtoToModel)
                    .collect(java.util.stream.Collectors.toList());
        }, "загрузки списка билетов");
    }

    // ===== CONVERTERS =====

    private Ticket convertTicketDtoToModel(TicketDto dto) {
        if (dto == null)
            return null;

        Ticket ticket = new Ticket();
        ticket.setId(dto.getId());
        ticket.setSessionId(dto.getSessionId());
        ticket.setClientName(dto.getClientName());
        ticket.setClientPhone(dto.getClientPhone());
        ticket.setSeatRow(dto.getSeatRow());
        ticket.setSeatNumber(dto.getSeatNumber());
        ticket.setStatus(dto.getStatus() != null ? dto.getStatus().toString() : null);
        ticket.setCreatedAt(dto.getCreatedAt());
        ticket.setUpdatedAt(dto.getUpdatedAt());

        // Конвертируем вложенный объект session
        if (dto.getSession() != null) {
            ticket.setSession(convertSessionDtoToModel(dto.getSession()));
        }

        return ticket;
    }
}
