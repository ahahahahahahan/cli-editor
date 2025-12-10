#!/usr/bin/env python3
"""
生成 PlantUML 图表的脚本
"""

import subprocess
import os
from pathlib import Path

def generate_diagram(puml_file, output_dir):
    """
    使用 PlantUML 生成图表
    
    Args:
        puml_file: .puml 文件路径
        output_dir: 输出目录
    """
    output_file = os.path.join(output_dir, Path(puml_file).stem + '.png')
    
    # 使用 PlantUML jar 文件或命令行
    try:
        # 尝试使用 plantuml 命令
        cmd = ['plantuml', '-png', puml_file, '-o', output_dir]
        subprocess.run(cmd, check=True, capture_output=True)
        print(f"✓ 生成成功: {output_file}")
        return True
    except (FileNotFoundError, subprocess.CalledProcessError):
        # 尝试使用 Java 直接运行 PlantUML jar
        try:
            # 下载或使用本地 jar
            jar_url = "https://sourceforge.net/projects/plantuml/files/plantuml.jar/download"
            jar_file = "plantuml.jar"
            
            # 如果没有 jar 文件，尝试下载
            if not os.path.exists(jar_file):
                print(f"正在下载 PlantUML jar 文件...")
                import urllib.request
                urllib.request.urlretrieve(jar_url, jar_file)
            
            cmd = ['java', '-jar', jar_file, '-png', puml_file, '-o', output_dir]
            subprocess.run(cmd, check=True, capture_output=True)
            print(f"✓ 生成成功: {output_file}")
            return True
        except Exception as e:
            print(f"✗ 生成失败 {puml_file}: {e}")
            return False

def main():
    """主函数"""
    # 创建输出目录
    output_dir = 'picture_new'
    os.makedirs(output_dir, exist_ok=True)
    
    # 需要生成的图表文件
    puml_files = [
        'picture_new/class_diagram.puml',
        'picture_new/package_state_diagram.puml',
        'picture_new/mainstream.puml',
        'picture_new/domain_model_1.puml',
        'picture_new/domain_model_2.puml',
    ]
    
    print("=" * 60)
    print("开始生成 PlantUML 图表...")
    print("=" * 60)
    
    success_count = 0
    for puml_file in puml_files:
        if os.path.exists(puml_file):
            print(f"\n处理: {puml_file}")
            if generate_diagram(puml_file, output_dir):
                success_count += 1
        else:
            print(f"✗ 文件不存在: {puml_file}")
    
    print("\n" + "=" * 60)
    print(f"完成! 成功生成 {success_count}/{len(puml_files)} 个图表")
    print("=" * 60)
    
    # 列出生成的文件
    print("\n生成的文件:")
    for file in os.listdir(output_dir):
        if file.endswith('.png'):
            filepath = os.path.join(output_dir, file)
            size = os.path.getsize(filepath)
            print(f"  - {file} ({size:,} bytes)")

if __name__ == '__main__':
    main()

