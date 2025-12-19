import React, { useState } from "react";
import ima9 from "./tgsrtc.webp";

const Bus = () => {
  const [from, setFrom] = useState("");
  const [to, setTo] = useState("");
  const [date, setDate] = useState("");
  const [buses, setBuses] = useState([]);
  const [message, setMessage] = useState("");
  const [seatsToBook, setSeatsToBook] = useState({});

  const searchBuses = async (e) => {
    e.preventDefault();
    setMessage("Searching...");

    const url = `http://localhost:8080/api/buses?from=${from}&to=${to}&date=${date}`;

    try {
      const response = await fetch(url);
      if (!response.ok) throw new Error("Failed to load buses");

      const data = await response.json();
      setBuses(data);

      setMessage(data.length === 0 ? "No buses found." : "");
    } catch (error) {
      setMessage("Error fetching buses. Please check server.");
    }
  };

  // ---- Booking ----
  const handleSeatChange = (busId, value) => {
    setSeatsToBook({ ...seatsToBook, [busId]: value });
  };

  const bookSeats = async (bus) => {
    const seats = Number(seatsToBook[bus.id] || 0);

    if (seats < 1) return alert("Enter valid seat count");
    if (seats > bus.availableSeats)
      return alert(`Only ${bus.availableSeats} seats available`);

    const passengerName = prompt("Enter passenger name:");
    const passengerEmail = prompt("Enter passenger email:");

    if (!passengerName || !passengerEmail) return;

    const payload = {
      busId: bus.id,
      passengerName,
      passengerEmail,
      seatsBooked: seats,
    };

    try {
      const res = await fetch("http://localhost:8080/api/bookings", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (!res.ok) throw new Error(await res.text());

      alert(`Booking Confirmed for ${bus.name}! Seats: ${seats}`);

      // refresh
      searchBuses({ preventDefault: () => {} });
    } catch (e) {
      alert("Booking failed, try again.");
    }
  };

  return (
    <>
      {/* Background container */}
      <div
        style={{
          position: "relative",
          minHeight: "100vh",
          width: "100%",
          backgroundImage: `url(${ima9})`,
          backgroundSize: "cover",
          backgroundPosition: "center",
          backgroundRepeat: "no-repeat",
        }}
      >
        {/* Centered search box */}
        <div
          style={{
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
            background: "rgba(255,255,255,0.92)",
            padding: "25px",
            borderRadius: "15px",
            width: "70%",
            maxWidth: "900px",
            boxShadow: "0px 4px 10px rgba(0,0,0,0.3)",
          }}
        >
          <h2 style={{ color: "salmon" }}>Find Your Bus 🚍</h2>

          <form onSubmit={searchBuses}>
            <input
              type="text"
              placeholder="From City"
              value={from}
              onChange={(e) => setFrom(e.target.value)}
              required
              style={{
                margin: "10px",
                padding: "12px",
                width: "25%",
                borderRadius: "8px",
                border: "1px solid gray",
              }}
            />

            <input
              type="text"
              placeholder="To City"
              value={to}
              onChange={(e) => setTo(e.target.value)}
              required
              style={{
                margin: "10px",
                padding: "12px",
                width: "25%",
                borderRadius: "8px",
                border: "1px solid gray",
              }}
            />

            <input
              type="date"
              value={date}
              onChange={(e) => setDate(e.target.value)}
              required
              style={{
                margin: "10px",
                padding: "12px",
                width: "25%",
                borderRadius: "8px",
                border: "1px solid gray",
              }}
            />

            <button
              type="submit"
              style={{
                padding: "12px 20px",
                margin: "10px",
                borderRadius: "8px",
                backgroundColor: "green",
                color: "white",
                border: "none",
                cursor: "pointer",
              }}
            >
              Search
            </button>
          </form>

          {message && <p>{message}</p>}

          {buses.length > 0 && (
            <div style={{ marginTop: "20px" }}>
              <h3>Available Buses</h3>

              <table
                border="1"
                style={{
                  width: "100%",
                  textAlign: "center",
                  borderCollapse: "collapse",
                }}
              >
                <thead>
                  <tr>
                    <th>Bus Name</th>
                    <th>From</th>
                    <th>To</th>
                    <th>Departure</th>
                    <th>Arrival</th>
                    <th>Date</th>
                    <th>Price</th>
                    <th>Seats</th>
                    <th>Book</th>
                  </tr>
                </thead>
                <tbody>
                  {buses.map((bus) => (
                    <tr key={bus.id}>
                      <td>{bus.name}</td>
                      <td>{bus.fromCity}</td>
                      <td>{bus.toCity}</td>
                      <td>{bus.departureTime}</td>
                      <td>{bus.arrivalTime}</td>
                      <td>{bus.travelDate}</td>
                      <td>₹{bus.price}</td>
                      <td>
                        <input
                          type="number"
                          max={bus.availableSeats}
                          min="1"
                          value={seatsToBook[bus.id] || ""}
                          onChange={(e) =>
                            handleSeatChange(bus.id, e.target.value)
                          }
                          style={{ width: "50px" }}
                        />
                      </td>
                      <td>
                        <button
                          style={{
                            background: "darkblue",
                            color: "white",
                            padding: "6px 10px",
                            border: "none",
                            borderRadius: "6px",
                            cursor: "pointer",
                          }}
                          onClick={() => bookSeats(bus)}
                        >
                          Book
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </>
  );
};

export default Bus;
