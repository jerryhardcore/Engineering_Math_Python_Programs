package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.external.Telemetry;

//Two wheel drive
//Οδήγηση με δύο μοτέρ 
//Γεράσιμος Χριστοφύλλης

//Το email στο οποίο βασίζεται αυτός ο κώδικας έχει "public class ArcadeDrive" χωρίς "extends OpMode" ή "@TeleOp
//Δεν είμαι σίγουρος αν έχω εισάγει/import όλα τα σωστά άρθρωμα ή αν η διαδρομή του package είναι σωστή

@TeleOp()
public class myOriginalArcadeDrive extends OpMode {
	private DcMotorEx motorLeft, motorRight;
	private Telemetry telemetry;
	public void init (HardwareMap hwMap, Telemetry telemetry) {
		this.telemetry = telemetry;
		motorRight = hwMap.get(DcMotorEx.class, "right_motor");
		motorLeft = hwMap.get(DcMotorEx.class, "left_motor");
		motorRight.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
		motorLeft.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
		
		motorLeft.setDirection(DcMotorEx.Direction.REVERSE);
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
		double spin = gamepad1.left_stick_x;
        double throttle = -gamepad1.left_stick_y;
	}
 
	public void drive(double throttle, double spin) {
		//@Override public void loop() { -> το παρακάτω δεν πάει κανονικά εκεί
		double leftPower = throttle + spin;
		double rightPower = throttle - spin;
		double largest = Math.max(Math.abs(leftPower),Math.abs(rightPower));
	
		//smooth acceleration from zero to low speed
		//ομαλή επιτάχυνση από μηδέν σε μικρές ταχύτητες
		
		if (largest > 1.0) {
			leftPower /= largest;
			rightPower /= largest;
		}
		
		if (Math.abs(spin) < 0.15) {
            double smooth_start_coeff = 10 * Math.abs(spin) - 0.5;
            spin = spin * smooth_start_coeff; 
		}
		
		if (Math.abs(throttle) < 0.15) {
            double smooth_start_coeff = 10 * Math.abs(throttle) - 0.5;
            throttle = throttle * smooth_start_coeff;
        }
		
		motorLeft.setPower(leftPower);
		motorRight.setPower(rightPower);
		
		double angle = Math.toDegrees(Math.atan2(throttle, spin));
		double average_motor_power = (Math.abs(leftPower) + Math.abs(rightPower)) / 2.0;
		
		telemetry.addData("Throttle","%.2f", throttle);
		telemetry.addData("Turn","%.2f", spin);
		telemetry.addData("Left Power","%.2f", leftPower);
		telemetry.addData("Right Power","%.2f", rightPower);
		telemetry.addData("Joystick Angle","%.2f", angle);
		telemetry.addData("average motor power:","%.2f", average_motor_power);
		
	}
	
	@Override
    public void stop() {
        setPower(0.0, 0.0);
        telemetry.addLine("STOP");
        telemetry.update();
	}
}
