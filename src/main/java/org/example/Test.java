package org.example;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.highgui.HighGui;
import org.opencv.videoio.Videoio;

public class Test {
    static {
        nu.pattern.OpenCV.loadLocally();
    }

    public static void main(String[] args) {

        VideoCapture camera = new VideoCapture(0, Videoio.CAP_DSHOW);

        if (!camera.isOpened()) {
            System.err.println("Erro ao abrir a câmera");
            return;
        }

        Mat frame = new Mat();

        while (true){
            camera.read(frame);
            HighGui.imshow("Webcam", frame);

            if(HighGui.waitKey(30) == 27) {
                System.out.println("Câmera desativada.");
                break;
            }
        }

        camera.release();
        HighGui.destroyAllWindows();
    }
}
