import os
import re

# Files that need Lombok restored
lombok_files = {
    'src/main/java/com/parkinglot/model/Vehicle.java': '@Data',
    'src/main/java/com/parkinglot/model/Floor.java': '@Getter',
    'src/main/java/com/parkinglot/model/Ticket.java': '@Data',
    'src/main/java/com/parkinglot/model/Payment.java': '@Data',
    'src/main/java/com/parkinglot/model/Reservation.java': '@Data',
    'src/main/java/com/parkinglot/model/DisplayBoard.java': '@Data',
    'src/main/java/com/parkinglot/model/ParkingSpot.java': '@Getter',
    'src/main/java/com/parkinglot/ParkingLot.java': '@Slf4j',
    'src/main/java/com/parkinglot/service/PaymentService.java': '@Slf4j',
    'src/main/java/com/parkinglot/service/ReservationService.java': '@Slf4j',
}

for filepath, annotation in lombok_files.items():
    if os.path.exists(filepath):
        with open(filepath, 'r') as f:
            content = f.read()
        
        # Add lombok import if not present
        if 'import lombok' not in content and annotation == '@Data':
            content = content.replace('package com.parkinglot', 'package com.parkinglot\n\nimport lombok.Data')
        elif 'import lombok' not in content and annotation == '@Getter':
            content = content.replace('package com.parkinglot', 'package com.parkinglot\n\nimport lombok.Getter')
        elif 'import lombok.extern.slf4j' not in content and annotation == '@Slf4j':
            content = content.replace('package com.parkinglot', 'package com.parkinglot\n\nimport lombok.extern.slf4j.Slf4j')
        
        # Add annotation before class if not present
        if annotation not in content:
            content = re.sub(r'(public class|public enum)', f'{annotation}\n\\1', content, count=1)
        
        with open(filepath, 'w') as f:
            f.write(content)

print("Restored Lombok annotations")
