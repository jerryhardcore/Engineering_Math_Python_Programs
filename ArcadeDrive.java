//
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.external.Telemetry;


@TeleOp()
public class ArcadeDrive {
	private DcMotorEx motorLeft, motorRight;
	private Telemetry telemetry;
	private double velocityRight=0.0;
	private double velocityLeft=0.0;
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
 
	public void drive(double throttle, double spin) {
		double leftPower = throttle + spin;
		double rightPower = throttle - spin;
		double largest = Math.max(Math.abs(leftPower),Math.abs(rightPower));
	
		if (largest > 1.0) {
			leftPower /= largest;
			rightPower /= largest;
		}
		motorLeft.setPower(leftPower);
		motorRight.setPower(rightPower);
		
	}
	
	@Override
    public void stop() {
        setPower(0.0, 0.0);
        telemetry.addLine("STOP");
        telemetry.update();
	}
}
