//
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.external.Telemetry;


@TeleOp()
public class ArcadeDrive extends OpMode {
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
	
		if (largest > 1.0) {
			leftPower /= largest;
			rightPower /= largest;
		}
		motorLeft.setPower(leftPower);
		motorRight.setPower(rightPower);
		
		double angle = Math.toDegrees(Math.atan2(throttle, spin));
		
		telemetry.addData("Throttle","%.2f", throttle);
		telemetry.addData("Turn","", spin);
		telemetry.addData("Left Power","%.2f", leftPower);
		telemetry.addData("Right Power","%.2f", rightPower);
		telemetry.addData("Joystick Angle","%.2f", angle);
		
	}
	
	@Override
    public void stop() {
        setPower(0.0, 0.0);
        telemetry.addLine("STOP");
        telemetry.update();
	}
}
