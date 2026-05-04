# 🏥 Spa Clinic Data Mining - Hệ Thống Khai Phá Dữ Liệu

> **Bài thi Khoa Khai phá Dữ liệu** — Nhóm 1, Lớp 22CN1

Ứng dụng Java sử dụng thư viện **Weka** để khai phá dữ liệu kinh doanh của một cơ sở Spa Clinic. Hệ thống triển khai 3 kỹ thuật khai phá dữ liệu chính: **Luật kết hợp (Apriori)**, **Cây quyết định (J48)**, và **Phân cụm (K-Means)**.

---

## 📋 Mục Lục

- [Tổng Quan](#-tổng-quan)
- [Chức Năng](#-chức-năng)
- [Cấu Trúc Dự Án](#-cấu-trúc-dự-án)
- [Yêu Cầu Hệ Thống](#-yêu-cầu-hệ-thống)
- [Hướng Dẫn Cài Đặt & Chạy](#-hướng-dẫn-cài-đặt--chạy)
- [Dữ Liệu](#-dữ-liệu)
- [Thành Viên Nhóm](#-thành-viên-nhóm)

---

## 🎯 Tổng Quan

Hệ thống phân tích dữ liệu hoạt động kinh doanh của Spa Clinic nhằm:

- **Phát hiện luật kết hợp** giữa các dịch vụ và khung giờ phục vụ (Apriori)
- **Xây dựng mô hình phân loại** dự đoán mức độ hài lòng của khách hàng (J48 Decision Tree)
- **Phân cụm khách hàng** thành các nhóm VIP / Thường xuyên / Vãng lai (SimpleKMeans)

Ứng dụng có giao diện đồ họa (**Java Swing GUI**) cho phép người dùng tương tác trực quan.

---

## ✨ Chức Năng

### Module 1: Luật Kết Hợp (Apriori)
- Phát hiện mối quan hệ giữa dịch vụ và khung giờ
- Gợi ý dịch vụ kèm theo dựa trên luật kết hợp
- Cấu hình `min_support = 10%`, `min_confidence = 70%`

### Module 2: Cây Quyết Định (J48)
- Phân loại mức độ hài lòng (Cao/Trung bình/Thấp)
- Gợi ý khung giờ tối ưu dựa trên hồ sơ khách hàng
- Input: Tuổi, Giới tính, Dịch vụ, Giá, Khách cũ/mới
- Tách dữ liệu 80/20 cho train/test

### Module 3: Phân Cụm (SimpleKMeans)
- Phân nhóm khách hàng thành 3 cụm
- Nhận diện loại khách hàng mới (VIP / Regular / Occasional)
- Chuẩn hóa dữ liệu trước khi phân cụm

### Giao Diện GUI
- Giao diện đồ họa Java Swing trực quan
- Nhập thông tin khách hàng → Nhận diện loại khách
- Chọn dịch vụ → Gợi ý dịch vụ kèm theo
- Nhập hồ sơ đặt lịch → Gợi ý khung giờ tối ưu

---

## 📁 Cấu Trúc Dự Án

```
Nhom1_BaithiKhovaKhaipha_22CN1/
├── README.md
├── Nhóm 1_DataMining.docx          # Báo cáo chi tiết
├── Nhóm-1-Khai-Phá-Dữ-Liệu.pptx   # Slide thuyết trình
├── v_Weka_Association.csv           # Dữ liệu luật kết hợp (gốc)
├── v_Weka_Clustering.csv            # Dữ liệu phân cụm (gốc)
├── v_Weka_DecisionTree.csv          # Dữ liệu cây quyết định (gốc)
│
└── Demo/                            # Mã nguồn ứng dụng Java
    ├── pom.xml                      # Maven configuration
    ├── build.bat                    # Script build thủ công
    ├── run-gui.bat                  # Script chạy GUI
    ├── csv/                         # File CSV dữ liệu
    ├── data/                        # File ARFF cho Weka
    │   ├── association_rules.arff
    │   ├── clustering.arff
    │   └── decision_tree.arff
    └── src/main/java/com/spaclinic/datamining/
        ├── SpaClinicDataMining.java         # Main class (Console)
        ├── association/
        │   ├── AssociationRuleMiner.java     # Apriori algorithm
        │   └── AssociationRule.java          # Rule model
        ├── classification/
        │   ├── DecisionTreeClassifier.java   # J48 classifier
        │   └── TimeSlotRecommendation.java   # Prediction model
        ├── clustering/
        │   ├── CustomerClustering.java       # K-Means clustering
        │   └── ClusterProfile.java           # Cluster model
        ├── controller/
        │   └── MainController.java           # Business logic controller
        ├── gui/
        │   └── SpaClinicGUI.java             # Swing GUI
        └── utils/
            ├── CSVToARFFConverter.java        # CSV → ARFF converter
            ├── DataLoader.java               # Data loading utility
            └── WekaUtils.java                # Weka helpers
```

---

## ⚙️ Yêu Cầu Hệ Thống

| Yêu cầu | Phiên bản |
|----------|-----------|
| **Java JDK** | 11 trở lên |
| **Maven** | 3.6+ (tùy chọn) |
| **Weka** | 3.8.6 |
| **OS** | Windows / macOS / Linux |

---

## 🚀 Hướng Dẫn Cài Đặt & Chạy

### Cách 1: Sử dụng Maven (Khuyến nghị)

```bash
# Clone repository
git clone https://github.com/phamngoc/Nhom1_BaithiKhovaKhaipha_22CN1.git
cd Nhom1_BaithiKhovaKhaipha_22CN1/Demo

# Build project
mvn clean compile

# Chạy Console mode
mvn exec:java -Dexec.mainClass="com.spaclinic.datamining.SpaClinicDataMining"

# Chạy GUI mode
mvn exec:java -Dexec.mainClass="com.spaclinic.datamining.gui.SpaClinicGUI"
```

### Cách 2: Build thủ công (không cần Maven)

1. Tải **Weka 3.8.6** từ [SourceForge](https://sourceforge.net/projects/weka/files/weka-3-8/3.8.6/)
2. Copy `weka.jar` vào thư mục `Demo/lib/`
3. Chạy:

```bat
cd Demo
build.bat        # Compile
run-gui.bat      # Chạy giao diện GUI
```

---

## 📊 Dữ Liệu

Dữ liệu mô phỏng hoạt động kinh doanh Spa Clinic, bao gồm:

| File | Mô tả | Số bản ghi |
|------|--------|------------|
| `v_Weka_Association.csv` | Giao dịch dịch vụ + khung giờ | ~2000+ |
| `v_Weka_DecisionTree.csv` | Hồ sơ khách + mức hài lòng | ~2000+ |
| `v_Weka_Clustering.csv` | Chỉ số hành vi khách hàng | ~300+ |

Dữ liệu CSV được tự động chuyển đổi sang định dạng **ARFF** (Weka) khi chạy ứng dụng.

---

## 🛠️ Công Nghệ Sử Dụng

- **Ngôn ngữ:** Java 11
- **Thư viện ML:** Weka 3.8.6
- **Thuật toán:** Apriori, J48 (C4.5), SimpleKMeans
- **GUI:** Java Swing
- **Build tool:** Maven / Manual compilation

---

## 👥 Thành Viên Nhóm

| STT | Họ và Tên | MSSV |
|-----|-----------|------|
| 1 | Thành viên 1 | - |
| 2 | Thành viên 2 | - |

> *Nhóm 1 — Lớp 22CN1*

---

## 📄 License

Dự án này được thực hiện cho mục đích học tập tại trường đại học.

---

<p align="center">
  <b>Nhóm 1 — Bài thi Khai phá Dữ liệu — 22CN1</b>
</p>
