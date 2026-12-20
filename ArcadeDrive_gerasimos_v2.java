package org.firstinspires.ftc.robotcontroller.external.samples;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

//Two wheel drive
//Οδήγηση με δύο μοτέρ 
//Γεράσιμος Χριστοφύλλης

@TeleOp()
public class ArcadeDrive_gerasimos_v2 extends OpMode {
    private DcMotor leftMotor;
    private DcMotor rightMotor;

    @Override
    public void init() {
		
		telemetry.addData("Status", "Initialized");
		
        leftMotor = hardwareMap.get(DcMotor.class, "left_motor");
        rightMotor = hardwareMap.get(DcMotor.class, "right_motor");

        leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//Reverses the direction of the left motor due to the orientation of it's installation
//Αντιστρέφει την κατεύθυνση του αριστερού μοτέρ, λόγου του προσανατολισμού της εγκατάστασης
        leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
    }
	
	@Override
    public void init_loop() {
    }
	
	@Override
    public void start() {
        telemetry.addLine("START");
        telemetry.update();
    }

    @Override
    public void loop() {

/**
 * Define gamepad input variables in double precision floating point data type, for when magnitude 
*and +- sign are needed for determining  quadrant of direction.
*Ορισμός μεταβλητών από το χειριστήριο με τύπο δεδομένων κινητής υποδιαστολής διπλής ακρίβειας,
*για όταν χρειάζονται μέτρο και πρόσημο για καθορισμό τεταρτημόριο κατεύθυνσης.
*/
        double x = gamepad1.left_stick_x;
        double y = -gamepad1.left_stick_y;

/**
 * Absolute value double floating point precision for when magnitude is needed without +- sign for principal vector.
*Απόλυτη μορφή τιμών διπλής ακρίβειας υποδιαστολής για όταν χρειάζεται το μέτρο χωρίς το πρόσημο για το κύριο διάνυσμα.
*/  
        double abs_x = Math.abs(x);
        double abs_y = Math.abs(y);

/**
 * Deadzone boundary for accidental activation of gamepad and smooth acceleration from zero to low speed
*Νεκρή ζώνη για τυχαία ενεργοποίηση χειριστήριου, ομαλή επιτάχυνση από μηδέν σε μικρές ταχύτητες.
*Sensitivity percentage coefficient gradient for transforming gamepad input to motor power output
*from 0%(0) for |x|=0.05 to 100%(1.0) for |x| =0.15, for low speed acceleration. Independent control for x and y.
*Συντελεστής διαβάθμισης ποσοστού ευαισθησίας για μετατροπή είσοδο από το χειριστήριο σε έξοδο ισχύ για μοτέρ, 
*από 0%(0) για |x|=0.05 μέχρι 100%(1.0) για |x| =0.15, για επιτάχυνση σε χαμηλές ταχύτητες. Ανεξάρτητος έλεγχος
*για x και y.
*/
        if (abs_x < 0.05) {
            x = 0.0;
            abs_x = 0.0;
        }
        else if (abs_x < 0.15) {
            double smooth_start_coeff = 10 * abs_x - 0.5;
            x = x * smooth_start_coeff; 
            abs_x = Math.abs(x);
        }
        if (abs_y < 0.05) {
            y = 0.0;
            abs_y = 0.0;
        }
        else if (abs_y < 0.15) {
            double smooth_start_coeff = 10 * abs_y - 0.5;
            y = y * smooth_start_coeff;
            abs_y = Math.abs(y);
        }

/**
* Turn Cartesian coordinates into polar 
*Vector angle of x and y produced from arctangent (atan2)
*Μετατροπή ορθογώνιες συντεταγμένες σε πολικές
*Γωνία διανύσματος x και y παράγεται από τόξο εφαπτομένης (atan2) 
*/
        double modulus = Math.hypot(abs_x, abs_y);
        double angle = Math.atan2(abs_y, abs_x);

//Normalize modulus of power vector.
//Κανονικοποίηση μέτρου διανύσματος ισχύος.
        if (modulus > 0.99) {
            modulus = 0.99;
        }

//determine quadrant of power vector or straight movement or spin. 
// Καθορισμού τεταρτημόριου διανύσματος ή ευθεία κίνηση ή περιστροφή.
        double l = 0.0, r = 0.0;
        double l_r_diff;
        boolean traction_activation = false;
        String direction = "not moving";

/**If there is movement from both x and y axes, and therefore subject to a quadrant vector profile
*Εάν υπάρχει κίνηση συγχρόνως από τους x και y άξονες, και επομένως, επάγεται σε προφίλ διανύσματος τεταρτημόριου
*/
        if (x != 0.0 && y != 0.0) {
//If 1st quadrant.
//Εάν 1ο τεταρτημόριο.
            if (x > 0.0 && y > 0.0) {
                direction = "forward right";
                l = modulus;
//Sine component.
//Συνιστώσα ημιτόνου.
                r = modulus * Math.sin(angle); 
//Antispin control: left and right motor differential adjusted at high speeds to improve traction. 
//Αντισπίν: διαφορικό αριστερών και δεξιών μοτέρ προσαρμόζεται σε μεγάλες ταχύτητες για να βελτιωθεί η πρόσφυση.
                l_r_diff = l - r;
                if (l_r_diff > 0.5 && l > 0.7) {
                    traction_activation = true;
                    r = r + (l_r_diff - 0.5) / 2.0;
                    l = l - (l_r_diff - 0.5) / 2.0;
                }
            } 
//If in 2nd quadrant
//Εάν 2ο τεταρτημόριο
            else if (x < 0.0 && y > 0.0) {
                direction = "forward left";
                l = modulus * Math.sin(angle);
                r = modulus;
                l_r_diff = r - l;
                if (l_r_diff > 0.5 && r > 0.7) {
                    traction_activation = true;
                    r = r - (l_r_diff - 0.5) / 2.0;
                    l = l + (l_r_diff - 0.5) / 2.0;
                }
            } 
//If 3rd quadrant.
//Εάν 3ο τεταρτημόριο.
            else if (x < 0.0 && y < 0.0) {
                direction = "reverse left";
                l = modulus * Math.sin(angle);
                r = modulus;
                l_r_diff = r - l;
                if (l_r_diff > 0.5 && r > 0.7) {
                    traction_activation = true;
                    r = r - (l_r_diff - 0.5) / 2.0;
                    l = l + (l_r_diff - 0.5) / 2.0;
                }
//Correct for reverse direction. 
//Διόρθωση για όπισθεν κατεύθυνση.
                r = -r;
                l = -l;
            } 
//If 4th quadrant.
//Εάν 4ο τεταρτημόριο.
            else {
                direction = "reverse right";
                l = modulus;
                r = modulus * Math.sin(angle);
                l_r_diff = l - r;
                if (l_r_diff > 0.5 && l > 0.7) {
                    traction_activation = true;
                    r = r + (l_r_diff - 0.5) / 2.0;
                    l = l - (l_r_diff - 0.5) / 2.0;
                }
                r = -r;
                l = -l;
            }
        }
//Only forward or reverse.
//Μόνο μπρος ή όπισθεν.
        else if (x == 0.0 && y != 0.0) {
            if (y > 0.0) {
                direction = "forward";
                l = r = modulus;
            }
            else {
                direction = "reverse";
                l = r = -modulus;
            }
        } 
        else if (x != 0.0 && y == 0.0) {
//If spinning clockwise (right).
//Εάν περιστρέφεται δεξιόστροφα.
            if (x > 0.0) {
                direction = "spinning right";
                l = modulus;
                r = -modulus;
            }
//If spinning counterclockwise (left).
//Εάν περιστρέφεται αριστερόστροφα.
            else {
                direction = "spinning left";
                r = modulus;
                l = -modulus;
            }
        } 
// Stationary
//Ακίνητο
        else {
            direction = "not moving";
            l = r = 0.0;
        }

        setPower(l, r);
//Μέσο όρο ισχύος μοτέρ
        double average_motor_power = (Math.abs(l) + Math.abs(r)) / 2.0;
//Variable values with associated reference that will be displayed on the Driver Station
//Τιμές μεταβλητών που θα τυπωθούν με το κατάλληλο μύνημα στην εφαρμογή διεπαφής του χειριστή
        telemetry.addData("direction:", direction);
        telemetry.addData("orientation degrees:", Math.toDegrees(angle));
        telemetry.addData("left wheels power:", l);
        telemetry.addData("right wheels power:", r);
        telemetry.addData("average motor power:", average_motor_power);
        telemetry.addData("traction/skid control activation:", traction_activation);
    }

    private void setPower(double l, double r) {
        leftMotor.setPower(l);
        rightMotor.setPower(r);
    }

    @Override
    public void stop() {
        setPower(0.0, 0.0);
        telemetry.addLine("STOP");
        telemetry.update();
    }
}
