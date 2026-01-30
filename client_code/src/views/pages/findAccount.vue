<template>
	<div>
		<div class="find_view">
			<div class="outTitle_view">
				<div class="outTilte">账号找回</div>
			</div>
			<el-form :model="findForm" class="find_box" ref="findFormRef">
				<div class="tab_view">
					<div class="tab" :class="pageType==1?'tab_active':''">输入手机号</div>
					<div class="tab" :class="pageType==2?'tab_active tab_active1':''">验证找回</div>
					<div class="tab" :class="pageType==3?'tab_active tab_active1 tab_active2':''">找回成功</div>
				</div>
				
				<div class="form_view" v-if="pageType==1">
					<el-form-item label="手机号" prop="shouji">
						<el-input v-model="findForm.shouji" placeholder="请输入注册时使用的手机号"></el-input>
					</el-form-item>
					<div class="btn_view">
						<el-button class="send_btn" @click="sendCode" type="primary">发送验证码</el-button>
					</div>
				</div>
				
				<div class="form_view" v-if="pageType==2">
					<el-form-item label="手机号" prop="shouji">
						<el-input v-model="findForm.shouji" readonly></el-input>
					</el-form-item>
					<el-form-item label="验证码" prop="code">
						<el-input v-model="findForm.code" placeholder="请输入验证码">
							<template #append>
								<el-button @click="sendCode" :disabled="countdown > 0">
									{{countdown > 0 ? countdown + 's后重发' : '重新发送'}}
								</el-button>
							</template>
						</el-input>
					</el-form-item>
					<div class="btn_view">
						<el-button class="find_btn" @click="findAccount" type="success">找回账号</el-button>
					</div>
				</div>
				
				<div class="form_view" v-if="pageType==3">
					<div class="success_view">
						<div class="success_icon">✓</div>
						<div class="success_text">账号找回成功</div>
						<div class="account_info">
							<div>您的账号为：{{accountInfo.zhanghao}}</div>
							<div>请使用原密码登录</div>
						</div>
					</div>
					<div class="btn_view">
						<el-button class="login_btn" @click="goToLogin" type="primary">去登录</el-button>
					</div>
				</div>
			</el-form>
		</div>
	</div>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance,
		onMounted
	} from 'vue';
	import { useRouter } from 'vue-router';
	
	const router = useRouter();
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const findFormRef = ref(null);
	
	const pageType = ref(1);
	const findForm = ref({
		shouji: '',
		code: ''
	});
	const accountInfo = ref({});
	const countdown = ref(0);
	let timer = null;
	
	// 发送验证码
	const sendCode = () => {
		if (!findForm.value.shouji) {
			context?.$toolUtil.message('请输入手机号', 'warning');
			return;
		}
		
		// 验证手机号格式
		const phoneReg = /^1[3456789]\d{9}$/;
		if (!phoneReg.test(findForm.value.shouji)) {
			context?.$toolUtil.message('请输入正确的手机号格式', 'warning');
			return;
		}
		
		context.$http({
			url: 'yonghu/sendCode',
			method: 'get',
			params: {
				shouji: findForm.value.shouji
			}
		}).then(res => {
			if (res.data && res.data.code == 0) {
				context?.$toolUtil.message('验证码发送成功', 'success');
				// 测试环境显示验证码
				if (res.data.code) {
					context?.$toolUtil.message(`测试验证码：${res.data.code}`, 'info');
				}
				pageType.value = 2;
				startCountdown();
			} else {
				context?.$toolUtil.message(res.data.msg, 'error');
			}
		});
	};
	
	// 开始倒计时
	const startCountdown = () => {
		countdown.value = 60;
		if (timer) {
			clearInterval(timer);
		}
		timer = setInterval(() => {
			countdown.value--;
			if (countdown.value <= 0) {
				clearInterval(timer);
				timer = null;
			}
		}, 1000);
	};
	
	// 找回账号
	const findAccount = () => {
		if (!findForm.value.code) {
			context?.$toolUtil.message('请输入验证码', 'warning');
			return;
		}
		
		context.$http({
			url: 'yonghu/findAccount',
			method: 'get',
			params: {
				shouji: findForm.value.shouji,
				code: findForm.value.code
			}
		}).then(res => {
			if (res.data && res.data.code == 0) {
				accountInfo.value = res.data;
				pageType.value = 3;
			} else {
				context?.$toolUtil.message(res.data.msg, 'error');
			}
		});
	};
	
	// 去登录
	const goToLogin = () => {
		router.push('/login');
	};
	
	onMounted(() => {
		// 组件挂载时的操作
	});
</script>

<style lang="scss" scoped>
	.find_view {
		background-image: url("http://clfile.zggen.cn/20250118/2e4ceeeee8254e16adf5ec27bff6ed95.jpg")!important;
		background-repeat: no-repeat;
		background-size: cover;
		min-height: 100vh;
		display: flex;
		justify-content: center;
		align-items: center;
		
		.outTitle_view {
			width: 100%;
			text-align: center;
			margin-bottom: 20px;
			
			.outTilte {
				color: #fff;
				font-size: 24px;
				font-weight: bold;
				text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
			}
		}
		
		.find_box {
			width: 400px;
			background-color: rgba(255, 255, 255, 0.9);
			border-radius: 10px;
			padding: 30px;
			box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
			
			.tab_view {
				display: flex;
				margin-bottom: 30px;
				border-bottom: 1px solid #eee;
				
				.tab {
					flex: 1;
					text-align: center;
					padding: 10px 0;
					position: relative;
					cursor: pointer;
					
					&.tab_active {
						color: #409EFF;
						font-weight: bold;
						
						&::after {
							content: '';
							position: absolute;
							bottom: -1px;
							left: 0;
							width: 100%;
							height: 2px;
							background-color: #409EFF;
						}
					}
				}
			}
			
			.form_view {
				.btn_view {
					text-align: center;
					margin-top: 20px;
					
					.send_btn, .find_btn, .login_btn {
						width: 100%;
						height: 40px;
					}
				}
				
				.success_view {
					text-align: center;
					padding: 20px 0;
					
					.success_icon {
						font-size: 60px;
						color: #67C23A;
						margin-bottom: 20px;
					}
					
					.success_text {
						font-size: 18px;
						font-weight: bold;
						margin-bottom: 20px;
					}
					
					.account_info {
						background-color: #f0f9ff;
						border: 1px solid #b3d8ff;
						border-radius: 4px;
						padding: 15px;
						margin-bottom: 20px;
						
						div {
							margin: 5px 0;
						}
					}
				}
			}
		}
	}
</style>