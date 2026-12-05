package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "IntakeOnly", group = "TeleOp")
public class IntakeOnly extends LinearOpMode {

    private DcMotor intake;

    @Override
    public void runOpMode() {
        // Check the FTC Sim "Motors" / "Hardware" tab on the right to verify this exact name
        intake = hardwareMap.get(DcMotor.class, "intake");

        // Flip to REVERSE if Right Trigger spits rings/balls out instead of pulling them in
        intake.setDirection(DcMotorSimple.Direction.FORWARD);

        waitForStart();

        while (opModeIsActive()) {
            double power = 0.0;

            if (gamepad1.right_trigger > 0.05) {
                power = gamepad1.right_trigger;   // Intake IN
            } else if (gamepad1.left_trigger > 0.05) {
                power = -gamepad1.left_trigger;   // Outtake OUT
            }

            intake.setPower(power);

            telemetry.addData("Intake Power", power);
            telemetry.update();
        }
    }
}
