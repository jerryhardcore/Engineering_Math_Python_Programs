//Γ' Πληροφορική, ΕΠΑΛ Μεσσήνης 
//Γεράσιμος Χριστοφύλλης 

//Έργο: πρόγραμμα λειτουργίας για Teleop iterative OpMode
//(επαναληπτικό χειροκίνητο operation mode), 3η έκδοση.

//Περίληψη του εγγράφου τεκμηρίωσης που συμπεριλαμβάνεται:

//Γενική δομή:
//Αρθρωτή/τμηματική δομή για την περαιτέρω στοχευμένη βελτίωση του κώδικα ανά κομμάτι.

//Υπέρκλάση καθολικής εμβέλειας: ArcadeDrive_v3,
//επεκτείνει το πλαίσιο του OpMode να συμπεριλαβει το αρχείο ArcadeDrive_v3.

//Περιέχει: 
//Μέθοδο καθολικής εμβέλειας της υπέρκλάσης telemetryMethodINIT(),
//για διαγνωστικό telemetry για τα 3 μοτέρ, 2 για κίνηση, 1 για μπάλα.
//Δύο αμετάβλητες υποκλάσεις καθολικής εμβέλειας, Manipulator, για το μοτέρ μπάλας,
//TwoWheelDrive, για τα δύο μοτέρ οδήγησης. 

//Η κάθε απ' τις 2 υποκλάσεις περιέχει: 
//Αρχική δήλωση των μεταβλητών και αντικείμενων που περιέχονται στις υποκλάσεις.
//Υπερφόρτωση κατασκευαστών (constructor overloading).
//Αρχικοποίηση φυσικών ιδιοτήτων των μοτέρ που του αντιστοιχούν στο hardwareMap.
//Μέθοδος για έλεγχο κίνησης, μέθοδος για telemetry κίνησης.

//Κύκλο ζωής προγράμματος:
//Εισαγωγή εξωτερικών αρθρώματων(module).
//Δημιουργία αντικείμενων για τα μοτέρ από τις αντίστοιχες κλάσεις τους που ορίζονται παρακάτω.

//init():
//Αρχικοποιεί τα δύο αντικείμενα για μοτέρ.
//Διαγνωστικό telemetry.

//start():
//Απενεργοποιεί την ενεργή ηλεκτρονική αντισταση των μοτέρ στην κύλιση
//(ανάλογο με απενεργοποίηση χειρόφρενο).
//Διαγνωστικό telemetry.

//loop():
//Τρέχει επαναληπτικά μέχρι παρέμβαση του stop().
//Αντλεί τιμές από τα αντικείμενα τηλεχειρισης και τα βάζει σε μεταβλητές.
//Καλεί μέθοδο οδήγησης, μέθοδο telemetry οδήγησης, μέθοδο χειρισμού μπάλας,
//μέθοδο telemetry χειρισμού μπάλας.

//stop():
//Σταματάει την επανάληψη του loop(), σταματάει τα 3 μοτέρ με μέθοδο διακοπής και 
//επανεκκίνησης του κωδικοποιητή του κάθε μοτέρ.
//Καλεί μέθοδο telemetry οδήγησης, για την επιβεβαίωση στον χειριστή ότι όλα έχουν σταματήσει.
//Ενεργοποιεί την ενεργή ηλεκτρονική αντίσταση των μοτέρ στην κύλιση 
//(ανάλογο με εργοποίηση χειρόφρενο).


package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp()
public class ArcadeDrive_v3 extends OpMode {
    private final TwoWheelDrive motorObj = new TwoWheelDrive();
	private final Manipulator manipulatorObj = new Manipulator();

    @Override
    public void init() {
        motorObj.init(hardwareMap);
		manipulatorObj.initManipulator(hardwareMap);
		
        telemetry.addLine("Status: Initialized");
        telemetryMethodINIT();
        telemetry.update();
    }

    @Override
    public void start() {
        telemetry.addLine("START");

		motorObj.leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
		motorObj.rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
		manipulatorObj.manipulatorMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        telemetryMethodINIT();
        telemetry.update();
    }

    @Override
    public void loop() {
        double spin = gamepad1.left_stick_x;
        double throttle = -gamepad1.left_stick_y;
		double catchThrow = -gamepad1.right_stick_y;

        motorObj.drive(throttle, spin);
        motorObj.telemetryMethod(motorObj.localThrottle, motorObj.localSpin, motorObj.leftPower, motorObj.rightPower, telemetry);
		
		manipulatorObj.activate(catchThrow);
		manipulatorObj.activateTelemetry(manipulatorObj.localCatchThrow, telemetry);
    }

    @Override
    public void stop() {
        telemetry.addLine("STOP");
		telemetry.addLine("Showing Last Exit Data For Diagnostics");

		motorObj.leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
		motorObj.rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
		manipulatorObj.manipulatorMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        
		motorObj.telemetryMethod(motorObj.localThrottle, motorObj.localSpin, motorObj.leftPower, motorObj.rightPower, telemetry);
		manipulatorObj.activateTelemetry(manipulatorObj.localCatchThrow, telemetry);
		telemetryMethodINIT();
		telemetry.update();
		
		motorObj.leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
		motorObj.rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
		manipulatorObj.manipulatorMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void telemetryMethodINIT() {
		telemetry.addData("Gamepad Info", gamepad1.toString());
		
		Object leftMotorPortValue;
		Object rightMotorPortValue;
		Object batteryVoltValue;
		Object manipulatorMotorPortValue;
		
		leftMotorPortValue = motorObj.leftMotor.getPortNumber();
		rightMotorPortValue = motorObj.rightMotor.getPortNumber();
		manipulatorMotorPortValue = manipulatorObj.manipulatorMotor.getPortNumber();
		
		try {
			batteryVoltValue = String.format("%.2f V", hardwareMap.voltageSensor.iterator().next().getVoltage());
		} catch (Exception e) {
			batteryVoltValue = "Battery Voltage Sensor Not Found";
		}
		
		telemetry.addLine("Motor Port:")
			.addData("Left", leftMotorPortValue)
			.addData("Right", rightMotorPortValue)
			.addData("Ball", manipulatorMotorPortValue);
		
		telemetry.addData("Battery Volts", batteryVoltValue);
    }

	public final class Manipulator {
		public DcMotorEx manipulatorMotor;
		public double localCatchThrow;
		
		public Manipulator() {
        }

        public Manipulator(HardwareMap hwMap) {
            initManipulator(hwMap);
        }
		
		public void initManipulator(HardwareMap hwMap) {
			manipulatorMotor = hwMap.get(DcMotorEx.class, "manipulator_motor");
			manipulatorMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
			manipulatorMotor.setDirection(DcMotorSimple.Direction.FORWARD);
		}
		
		public void activate(double catchThrow) {
			localCatchThrow = catchThrow;
			manipulatorMotor.setPower(catchThrow);
		}
			
		public void activateTelemetry(double localCatchThrow, Telemetry telemetry) {
			telemetry.addLine("Ball")
				.addData("Power", "%.2f", localCatchThrow)
				.addData("Amps", "%.2f", manipulatorMotor.getCurrent(CurrentUnit.AMPS))
				.addData("Ticks/s", "%.1f", manipulatorMotor.getVelocity());
			if (localCatchThrow > 0.05) {
				telemetry.addData("Manipulator mode:","Catch");
			} else if (localCatchThrow < -0.05) {
				telemetry.addData("Manipulator mode:","Throw");
			} else {
				telemetry.addData("Manipulator mode:","Neutral");
			}
		}
	}

    public final class TwoWheelDrive {
        public DcMotorEx leftMotor, rightMotor;
        public double localThrottle, localSpin, leftPower, rightPower;
        public double angle, temp_variable, largest, smooth_start_coeff;
        public String direction = "Stopped";

        public TwoWheelDrive() {
        }

        public TwoWheelDrive(HardwareMap hwMap) {
            init(hwMap);
        }

        public void init(HardwareMap hwMap) {
            leftMotor = hwMap.get(DcMotorEx.class, "left_motor");
            rightMotor = hwMap.get(DcMotorEx.class, "right_motor");
            leftMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            rightMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        }

        public void drive(double throttle, double spin) {
            if (Math.abs(spin) < 0.15) {
                smooth_start_coeff = 10 * Math.abs(spin) - 0.5;
                spin = spin * smooth_start_coeff;
            }

            if (Math.abs(throttle) < 0.15) {
                smooth_start_coeff = 10 * Math.abs(throttle) - 0.5;
                throttle = throttle * smooth_start_coeff;
            }

            if (Math.abs(throttle) < 0.2 || Math.abs(throttle) > 0.85) {
                spin = spin * 0.75;
            }

            localThrottle = throttle;
			localSpin = spin;

            leftPower = throttle + spin;
            rightPower = throttle - spin;

            if (throttle < 0) {
                temp_variable = leftPower;
                leftPower = rightPower;
                rightPower = temp_variable;
            }

            largest = Math.max(Math.abs(leftPower), Math.abs(rightPower));

            if (largest > 1.0) {
                leftPower /= largest;
                rightPower /= largest;
            }

            leftMotor.setPower(leftPower);
            rightMotor.setPower(rightPower);
        }

        public void telemetryMethod(double localThrottle, double localSpin, double leftPower, double rightPower, Telemetry telemetry) { 
			if (localThrottle != 0) {
				if (localThrottle >= 0) {
					angle = Math.toDegrees(Math.atan2(localSpin, localThrottle));
				} else {
					angle = Math.toDegrees(Math.atan2(localSpin, -localThrottle));
				}
			} else {
				angle = 0;
			}

            if (Math.abs(localSpin) < 0.05 && localThrottle >= 0.05) {
                direction = "Forward";
            }
            else if (localSpin <= -0.05 && Math.abs(localThrottle) < 0.05) {
                direction = "Spin Left";
            }
            else if (Math.abs(localThrottle) < 0.05 && localSpin >= 0.05) {
                direction = "Spin Right";
            }
            else if (Math.abs(localSpin) < 0.05 && localThrottle <= -0.05) {
                direction = "Reverse";
            }
            else if (localThrottle >= 0.05 && localSpin >= 0.05) {
                direction = "Forward Right";
            }
            else if (localThrottle >= 0.05 && localSpin <= -0.05) {
                direction = "Forward Left";
            }
            else if (localThrottle <= -0.05 && localSpin >= 0.05) {
                direction = "Reverse Right";
            }
            else if (localThrottle <= -0.05 && localSpin <= -0.05) {
                direction = "Reverse Left";
            }
            else if (Math.abs(localThrottle) < 0.05 && Math.abs(localSpin) < 0.05) {
                direction = "Stopped";
            }

			telemetry.addLine("Left:")
				.addData("Power", "%.2f", leftPower)
				.addData("Amps", "%.2f", leftMotor.getCurrent(CurrentUnit.AMPS))
				.addData("Ticks/s", "%.1f", leftMotor.getVelocity());
			
			telemetry.addLine("Right:")
				.addData("Power", "%.2f", rightPower)
				.addData("Amps", "%.2f", rightMotor.getCurrent(CurrentUnit.AMPS))
				.addData("Ticks/s", "%.1f", rightMotor.getVelocity());
			
			telemetry.addLine().addData("Throttle", "%.2f", localThrottle).addData("Spin", "%.2f", localSpin);
				
			telemetry.addLine("Direction:").addData("angle", "%.1f", angle).addData("", "%s", direction);
        }
    }
}
