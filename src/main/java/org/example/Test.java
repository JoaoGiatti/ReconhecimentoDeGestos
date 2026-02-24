package org.example;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Size;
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

            Imgproc.cvtColor(frame, frame, Imgproc.COLOR_BGR2GRAY); // escala cinza (melhor processamento de diferença)
            Imgproc.GaussianBlur(frame, frame, new Size(5,5), 0); // reduz ruído
            Imgproc.threshold(frame, frame, 100, 255, Imgproc.THRESH_BINARY); // branco e preto

            if(HighGui.waitKey(30) == 27) {
                System.out.println("Câmera desativada.");
                break;
            }
        }

        camera.release();
        HighGui.destroyAllWindows();
    }
}
