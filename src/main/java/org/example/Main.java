package org.example;

import org.opencv.core.*;
import org.opencv.highgui.HighGui;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

import java.util.ArrayList;
import java.util.List;

public class Main {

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

            if (!camera.read(frame) || frame.empty()) {
                System.err.println("Erro ao capturar frame");
                continue;
            }

            Mat processed = new Mat();

            // PRÉ-PROCESSAMENTO
            Imgproc.cvtColor(frame, processed, Imgproc.COLOR_BGR2GRAY); // escala cinza (melhor processamento de diferença)
            Imgproc.GaussianBlur(processed, processed, new Size(5,5), 0); // reduz ruído
            Imgproc.threshold(processed, processed, 100, 255, Imgproc.THRESH_BINARY); // branco e preto

            Mat kernel = Imgproc.getStructuringElement(
                    Imgproc.MORPH_ELLIPSE,
                    new Size(7, 7)
            );

            Imgproc.morphologyEx(
                    frame,
                    frame,
                    Imgproc.MORPH_CLOSE,
                    kernel
            );

            // CONTORNOS
            List<MatOfPoint> contours = new ArrayList<>();
            Mat hierarchy = new Mat();

            Imgproc.findContours(
                    processed,
                    contours,
                    hierarchy,
                    Imgproc.RETR_EXTERNAL,
                    Imgproc.CHAIN_APPROX_NONE
            );

            Imgproc.drawContours(
                    frame,
                    contours,
                    -1,
                    new Scalar(0, 255, 0), // verde
                    2
            );

            // MAIOR CONTORNO

            double maxArea = 0;
            int maxIndex = -1;

            for (int i = 0; i < contours.size(); i++) {
                double area = Imgproc.contourArea(contours.get(i));

                if (area > maxArea) {
                    maxArea = area;
                    maxIndex = i;
                }
            }

            if (maxIndex != -1) {
                Imgproc.drawContours(
                        frame,
                        contours,
                        maxIndex,
                        new Scalar(0, 0, 255),
                        3
                );
            }

            // CONVEX HULL

            if (maxIndex != -1){
                MatOfInt hull = new MatOfInt();

                Imgproc.convexHull(
                        contours.get(maxIndex),
                        hull
                );

                MatOfPoint contour = contours.get(maxIndex);
                List<Point> contourPoints = contour.toList();
                List<Point> hullPointsList = new ArrayList<>();

                for (int index : hull.toArray()) {
                    hullPointsList.add(contourPoints.get(index));
                }

                MatOfPoint hullPoints = new MatOfPoint();
                hullPoints.fromList(hullPointsList);

                Imgproc.drawContours(
                        frame,
                        List.of(hullPoints),
                        -1,
                        new Scalar(255, 0, 0), // azul
                        2
                );

                // CONVEXITY DEFECTS

                MatOfInt4 defects = new MatOfInt4();

                Imgproc.convexityDefects(
                        contours.get(maxIndex),
                        hull,
                        defects
                );

                if (defects.rows() > 0) {

                    List<Integer> defectList = defects.toList();

                    int fingerCount = 0;

                    for (int i = 0; i < defectList.size(); i += 4) {

                        int startIdx = defectList.get(i);
                        int endIdx = defectList.get(i + 1);
                        int farIdx = defectList.get(i + 2);
                        int depth = defectList.get(i + 3);

                        Point start = contourPoints.get(startIdx);
                        Point end = contourPoints.get(endIdx);
                        Point far = contourPoints.get(farIdx);

                        // filtrar por profundidade (ajustável)
                        if (depth > 9000) {

                            fingerCount++;

                            Imgproc.circle(frame, far, 5, new Scalar(0, 255, 255), -1); // amarelo no vale
                            Imgproc.line(frame, start, end, new Scalar(255, 255, 0), 2);
                        }
                    }

                    Imgproc.putText(
                            frame,
                            "Dedos: " + (fingerCount + 1),
                            new Point(50, 50),
                            Imgproc.FONT_HERSHEY_SIMPLEX,
                            1.5,
                            new Scalar(0, 0, 255),
                            3
                    );
                }
            }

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