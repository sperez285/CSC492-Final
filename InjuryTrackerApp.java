import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class SensorData {
    private double heartRate;
    private double speed;
    private double acceleration;
    private double fatigueLevel;

    public SensorData(double heartRate, double speed, double acceleration, double fatigueLevel) 
    {
        this.heartRate = heartRate;
        this.speed = speed;
        this.acceleration = acceleration;
        this.fatigueLevel = fatigueLevel;
    }

    public double getHeartRate() 
    {
        return heartRate;
    }

    public double getSpeed() 
    {
        return speed;
    }

    public double getAcceleration() 
    {
        return acceleration;
    }

    public double getFatigueLevel()
     {
        return fatigueLevel;
    }
}

class Athlete {
    private int athleteID;
    private String name;
    private List<SensorData> sensorHistory;

    public Athlete(int athleteID, String name) 
    {
        this.athleteID = athleteID;
        this.name = name;
        this.sensorHistory = new ArrayList<>();
    }

    public void addSensorData(SensorData data)
     {
        sensorHistory.add(data);
    }

    public List<SensorData> getSensorHistory() 
    {
        return sensorHistory;
    }

    public String getName() 
    {
        return name;
    }
}

class LSTMModel {
    public double analyzeTimeSeries(List<SensorData> history) 
    {
        if (history.isEmpty()) 
        {
            return 0.0;
        }

        double fatigueTrend = 0.0;
        double heartRateTrend = 0.0;
        double accelerationTrend = 0.0;

        for (SensorData data : history) 
        {
            fatigueTrend += data.getFatigueLevel();
            heartRateTrend += data.getHeartRate();
            accelerationTrend += data.getAcceleration();
        }

        fatigueTrend /= history.size();
        heartRateTrend /= history.size();
        accelerationTrend /= history.size();

        double lstmRiskScore = 0.0;

        if (fatigueTrend > 65) 
        {
            lstmRiskScore += 35;
        }

        if (heartRateTrend > 155) 
        {
            lstmRiskScore += 30;
        }

        if (accelerationTrend > 3.0) 
        {
            lstmRiskScore += 25;
        }

        return Math.min(lstmRiskScore, 100);
    }
}

class RandomForestModel {
    private Random random;

    public RandomForestModel() 
    {
        random = new Random();
    }

    public String classifyRisk(double lstmScore, SensorData latestData)
     {
        int highRiskVotes = 0;
        int mediumRiskVotes = 0;
        int lowRiskVotes = 0;

        for (int tree = 0; tree < 5; tree++) 
            {
            double score = lstmScore;

            if (latestData.getFatigueLevel() > 70) {
                score += 15;
            }

            if (latestData.getHeartRate() > 160) {
                score += 10;
            }

            if (latestData.getSpeed() < 12 && latestData.getFatigueLevel() > 60) {
                score += 10;
            }

            score += random.nextInt(10);

            if (score >= 70) {
                highRiskVotes++;
            } else if (score >= 40) {
                mediumRiskVotes++;
            } else {
                lowRiskVotes++;
            }
        }

        if (highRiskVotes >= mediumRiskVotes && highRiskVotes >= lowRiskVotes) 
        {
            return "HIGH";
        } 
        else if (mediumRiskVotes >= lowRiskVotes) 
        {
            return "MEDIUM";
        } 
        else 
        {
            return "LOW";
        }
    }
}

class InjuryPredictionEngine {
    private LSTMModel lstmModel;
    private RandomForestModel randomForestModel;

    public InjuryPredictionEngine() 
    {
        lstmModel = new LSTMModel();
        randomForestModel = new RandomForestModel();
    }

    public void predictRisk(Athlete athlete) {
        List<SensorData> history = athlete.getSensorHistory();

        if (history.isEmpty()) 
        {
            System.out.println("No sensor data available.");
            return;
        }

        SensorData latestData = history.get(history.size() - 1);

        double lstmScore = lstmModel.analyzeTimeSeries(history);
        String riskLevel = randomForestModel.classifyRisk(lstmScore, latestData);

        System.out.println("\n--- Injury Risk Report ---");
        System.out.println("Athlete: " + athlete.getName());
        System.out.println("Risk Score: " + lstmScore);
        System.out.println("Risk Level: " + riskLevel);

        if (riskLevel.equals("HIGH")) 
        {
            System.out.println("ALERT: Athlete may be at high risk of injury.");
            System.out.println("Recommendation: Reduce workload and schedule medical evaluation.");
        } 
        else if (riskLevel.equals("MEDIUM")) 
        {
            System.out.println("Warning: Monitor athlete closely and adjust training intensity.");
        }
         else 
        {
            System.out.println("Risk is low. Athlete can continue normal training.");
        }
    }
}

public class InjuryTrackerApp {
    public static void main(String[] args) {
        Athlete athlete = new Athlete(1, "Player One");
        Athlete athlete2 = new Athlete(2, "Player Two");
        Athlete athlete3 = new Athlete(3, "Player Three");
        Athlete athlete4 = new Athlete(4, "Player Four");



        athlete.addSensorData(new SensorData(145, 18.2, 2.5, 55));
        athlete2.addSensorData(new SensorData(152, 17.5, 2.9, 72));
        athlete3.addSensorData(new SensorData(160, 15.8, 3.2, 65));

        athlete4.addSensorData(new SensorData(168, 13.5, 3.5, 70));

        InjuryPredictionEngine engine = new InjuryPredictionEngine();
        engine.predictRisk(athlete);
        engine.predictRisk(athlete2);
        engine.predictRisk(athlete3);
        engine.predictRisk(athlete4);
    }
}