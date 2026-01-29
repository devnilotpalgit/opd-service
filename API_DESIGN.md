# API Design - OPD Token Service

## Base URL
`/api/v1`

## Endpoints

### Doctor Management

#### `POST /doctors`
Create a new doctor.
- **Body**:
  ```json
  {
    "name": "Dr. Smith"
  }
  ```
- **Response**: `Doctor` object.

#### `GET /doctors`
List all doctors.

### Slot Management

#### `POST /doctors/{doctorId}/slots`
Create time slots for a doctor.
- **Body**:
  ```json
  {
    "startTime": "2023-10-27T10:00:00",
    "endTime": "2023-10-27T10:30:00",
    "capacity": 5
  }
  ```

#### `GET /doctors/{doctorId}/slots`
Get available slots for a doctor.

### Token Booking

#### `POST /bookings`
Book a token for a patient.
- **Body**:
  ```json
  {
    "doctorId": 1,
    "slotId": 10,
    "patientName": "John Doe",
    "source": "ONLINE"
  }
  ```
- **Source Options**: `ONLINE`, `WALK_IN`, `PAID_APP`

#### `POST /doctors/{doctorId}/emergency`
Trigger an emergency booking. Reallocates existing appointments if necessary.
- **Body**:
  ```json
  {
    "patientName": "Emergency Patient"
  }
  ```
