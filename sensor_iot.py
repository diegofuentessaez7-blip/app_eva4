import pymongo
import time
import random
import datetime
import hashlib
import certifi
import sys

# Configuration
CONNECTION_STRING = "mongodb://admin:eva4@ac-1keiwpv-shard-00-00.s94knac.mongodb.net:27017/?ssl=true&authSource=admin&retryWrites=true&w=majority"
DB_NAME = "SecurePharma"
COLLECTION_NAME = "sensor_data"
DEVICE_ID = "SP-GATEWAY-01"
LOCATION = "Cold_Storage_Area_A"

def get_timestamp():
    return datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")

def log(level, message):
    print(f"[{get_timestamp()}] [{level}] {message}")

def generate_integrity_hash(payload_string):
    return hashlib.sha256(payload_string.encode()).hexdigest()

def connect_to_database():
    try:
        client = pymongo.MongoClient(CONNECTION_STRING, tlsCAFile=certifi.where())
        # Force connection verification
        client.admin.command('ping')
        return client[DB_NAME][COLLECTION_NAME]
    except Exception as e:
        log("ERROR", f"Database connection failed: {e}")
        sys.exit(1)

def simulate_sensor_cycle(collection):
    log("INFO", f"Starting IoT Telemetry Service. Device: {DEVICE_ID}")
    
    while True:
        try:
            # Sensor Data Simulation
            temp = round(random.uniform(3.0, 6.0), 2)
            if random.random() > 0.95:
                temp = round(random.uniform(8.5, 12.0), 2) # Simulate anomaly

            hum = round(random.uniform(35.0, 55.0), 1)
            current_time = datetime.datetime.now(datetime.timezone.utc)

            # Data Integrity
            raw_data_string = f"{DEVICE_ID}{temp}{hum}{current_time}"
            data_hash = generate_integrity_hash(raw_data_string)

            # Payload Construction
            payload = {
                "device_id": DEVICE_ID,
                "location": LOCATION,
                "temperature": temp,
                "humidity": hum,
                "timestamp": current_time,
                "status": "NOMINAL" if temp <= 8.0 else "CRITICAL",
                "integrity_hash": data_hash
            }

            # Database Insertion
            result = collection.insert_one(payload)
            
            log("DATA", f"Telemetry sent. ID: {result.inserted_id} | T: {temp}C | H: {hum}% | Status: {payload['status']}")

            time.sleep(5)

        except Exception as e:
            log("ERROR", f"Transmission loop error: {e}")
            time.sleep(5)

if __name__ == "__main__":
    try:
        db_collection = connect_to_database()
        log("INFO", "Connection to MongoDB Atlas established successfully.")
        simulate_sensor_cycle(db_collection)
    except KeyboardInterrupt:
        log("WARN", "Service stopped by user.")