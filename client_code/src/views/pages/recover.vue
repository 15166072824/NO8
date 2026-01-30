<template>
	<div>
		<div class="recover_view">
			<div class="outTitle_view">
				<div class="outTilte">账号找回</div>
			</div>
			<el-form :model="recoverForm" class="recover_box">
				<div class="list_item">
					<div class="item_label">手机号</div>
					<el-input v-model="recoverForm.shouji" class="list_inp" placeholder="请输入绑定的手机号"></el-input>
				</div>
				<div class="list_item">
					<div class="item_label">验证码</div>
					<el-input v-model="recoverForm.code" class="list_inp" placeholder="请输入验证码">
						<template #append>
							<el-button @click="sendCode" :disabled="codeBtnDisabled">
								{{ codeBtnText }}
							</el-button>
						</template>
					</el-input>
				</div>
				<div class="list_btn">
					<el-button type="primary" class="recover_btn" @click="handleRecover">确认找回</el-button>
					<div class="r-login" @click="goLogin">返回登录</div>
				</div>
			</el-form>
		</div>
	</div>
</template>
<script setup>
	import {
		ref,
		getCurrentInstance,
		onMounted,
	} from 'vue';
	import { ElMessage } from 'element-plus';
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	onMounted(()=>{
	})
	const recoverForm = ref({
		shouji: '',
		code: ''
	})
	const codeBtnDisabled = ref(false)
	const codeBtnText = ref('获取验证码')
	const sendCode = () => {
		if (!recoverForm.value.shouji) {
			ElMessage.warning('请输入手机号')
			return
		}
		const phoneReg = /^1[3-9]\d{9}$/
		if (!phoneReg.test(recoverForm.value.shouji)) {
			ElMessage.warning('请输入正确的手机号')
			return
		}
		context?.$http({
			url: 'yonghu/sendVerifyCode',
			method: 'post',
			params: {
				shouji: recoverForm.value.shouji
			}
		}).then((res) => {
			if (res.code == 0) {
				ElMessage.success('验证码发送成功，请查看控制台')
				let count = 60
				codeBtnDisabled.value = true
				const timer = setInterval(() => {
					count--
					codeBtnText.value = `${count}秒后重新获取`
					if (count <= 0) {
						clearInterval(timer)
						codeBtnDisabled.value = false
						codeBtnText.value = '获取验证码'
					}
				}, 1000)
			}
		})
	}
	const handleRecover = () => {
		if (!recoverForm.value.shouji) {
			ElMessage.warning('请输入手机号')
			return
		}
		if (!recoverForm.value.code) {
			ElMessage.warning('请输入验证码')
			return
		}
		context?.$http({
			url: 'yonghu/recover',
			method: 'post',
			params: {
				shouji: recoverForm.value.shouji,
				code: recoverForm.value.code
			}
		}).then((res) => {
			if (res.code == 0) {
				ElMessage.success('账号找回成功，请重新登录')
				setTimeout(() => {
					context?.$router.push('/login')
				}, 1500)
			}
		})
	}
	const goLogin = () => {
		context?.$router.push('/login')
	}
</script>

<style lang="scss" scoped>
	.recover_view {
        background-image: url("http://clfile.zggen.cn/20250118/2e4ceeeee8254e16adf5ec27bff6ed95.jpg")!important;
		.outTitle_view {
			.outTilte {
			}
		}
		.recover_box {
			.list_item {
				.item_label {
				}
				:deep(.list_inp) {
				}
				:deep(.list_sel) {
					.select-trigger{
						height: 100%;
						.el-input{
							height: 100%;
						}
					}
				}
			}
			.list_btn {
				:deep(.el-button--primary) {
				}
				:deep(.el-button--primary:hover) {
				}
				.r-login {
				}
			}
		}
	}
</style>
<style>
.recover_view{
    min-height: 100vh;
    position: relative;
    background: url(http://clfile.zggen.cn/20250118/2e4ceeeee8254e16adf5ec27bff6ed95.jpg) no-repeat center center / cover;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
}

.recover_view .recover_box{
    width: 600px;
    margin: 20px  40% 40px 0;
    padding: 30px 60px 30px 20px;
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    border-radius: 10px;
    background: #fff;
    border:10px solid #ddd;
}

.recover_view .outTitle_view{
    display: flex;
    align-items: center;
    padding: 0px 0px 20px;
    margin: 0 40% 0 0;
}
.recover_view .outTitle_view .outTilte{
    color: #333;
    font-size: 26px;
    font-weight: 600;
}

.recover_view .recover_box .list_item{
    display: flex;
    align-items: center;
    width: 100%;
    justify-content: flex-start;
    margin: 0px 0px 20px;
}
.recover_view .recover_box .list_item .item_label{
    width: 120px;
    text-align: right;
    box-sizing: border-box;
    font-size: 16px;
}
.recover_view .recover_box .list_item .list_inp{
    height: 36px;
    line-height: 36px;
    border:none;
    border-bottom: 1px solid rgb(221, 221, 221);
    padding: 0px 10px;
    width: calc(100% - 120px);
    box-sizing: border-box;
    font-size: 15px;
}

.recover_view .recover_box .list_btn{
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    width: 100%;
    margin: 0px;
    padding: 0px 0px 0px 120px;
}

.recover_view .recover_box .list_btn .recover_btn{
    margin: 0px 10px 0px 0px;
    padding: 0px 24px;
    width: auto;
    height: 40px;
    font-size: 16px;
    color: rgb(255, 255, 255);
    border-radius: 0px;
    border: 0px;
    background: var(--theme);
    cursor: pointer;
}

.recover_view .recover_box .list_btn .r-login{
    width: 100%;
    text-align: right;
    cursor: pointer;
    padding: 10px 0px 0px;
    font-size: 15px;
    color: #666;
}
.recover_view .recover_box .list_btn .r-login:hover{
    text-decoration:underline;
}

.recover_view .recover_box :deep(.el-input-group__append) {
    background-color: var(--theme);
    color: #fff;
    border: none;
    cursor: pointer;
}

.recover_view .recover_box :deep(.el-input-group__append .el-button) {
    color: #fff;
    border: none;
    background: transparent;
}

.recover_view .recover_box :deep(.el-input-group__append .el-button:disabled) {
    color: #ddd;
}
</style>